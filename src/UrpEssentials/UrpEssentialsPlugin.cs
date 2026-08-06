using System.Diagnostics.CodeAnalysis;
using CounterStrikeSharp.API;
using CounterStrikeSharp.API.Core;
using CounterStrikeSharp.API.Core.Attributes;
using CounterStrikeSharp.API.Core.Attributes.Registration;
using CounterStrikeSharp.API.Modules.Admin;
using CounterStrikeSharp.API.Modules.Commands;
using Microsoft.Extensions.Logging;

namespace UrpEssentials;

[MinimumApiVersion(300)]
public sealed class UrpEssentialsPlugin : BasePlugin, IPluginConfig<UrpEssentialsConfig>
{
    public override string ModuleName => "URP Essentials";
    public override string ModuleVersion => "1.0.0";
    public override string ModuleAuthor => "URP";
    public override string ModuleDescription => "Greetings, server rules, connect announcements and per-map stats.";

    public UrpEssentialsConfig Config { get; set; } = new();

    private readonly Dictionary<ulong, PlayerStats> _stats = new();
    private int _roundNumber;

    public void OnConfigParsed(UrpEssentialsConfig config)
    {
        config.Welcome.DelaySeconds = Math.Clamp(config.Welcome.DelaySeconds, 0f, 60f);
        config.Announcements.RulesReminderEveryRounds = Math.Max(0, config.Announcements.RulesReminderEveryRounds);

        if (string.IsNullOrWhiteSpace(config.AnnouncePermission))
        {
            config.AnnouncePermission = "@css/chat";
        }

        Config = config;
    }

    public override void Load(bool hotReload)
    {
        RegisterListener<Listeners.OnMapStart>(OnMapStart);
        RegisterListener<Listeners.OnMapEnd>(OnMapEnd);

        if (hotReload)
        {
            foreach (var player in Utilities.GetPlayers().Where(IsRealPlayer))
            {
                TrackPlayer(player);
            }
        }

        Logger.LogInformation("URP Essentials loaded (rules lines: {Count}).", GetRules().Count);
    }

    private void OnMapStart(string mapName)
    {
        _stats.Clear();
        _roundNumber = 0;
    }

    private void OnMapEnd()
    {
        if (!Config.Stats.Enabled || !Config.Stats.ShowSummaryOnMapEnd)
        {
            _stats.Clear();
            return;
        }

        foreach (var player in Utilities.GetPlayers().Where(IsRealPlayer))
        {
            if (_stats.TryGetValue(player.SteamID, out var stats))
            {
                Reply(player, Localize("urp.stats.summary", stats.Kills, stats.Deaths, stats.Assists, stats.KillDeathRatio));
            }
        }

        _stats.Clear();
    }

    [GameEventHandler]
    public HookResult OnPlayerConnectFull(EventPlayerConnectFull @event, GameEventInfo info)
    {
        var player = @event.Userid;
        if (!IsRealPlayer(player))
        {
            return HookResult.Continue;
        }

        TrackPlayer(player);

        if (Config.Announcements.AnnounceConnect)
        {
            Broadcast(Localize("urp.announce.connect", player.PlayerName));
        }

        if (Config.Welcome.Enabled)
        {
            // The client is not ready for chat messages on the very first frame of the connection.
            var slot = player.Slot;
            var delay = Math.Max(Config.Welcome.DelaySeconds, 0.1f);
            AddTimer(delay, () => SendWelcome(slot));
        }

        return HookResult.Continue;
    }

    [GameEventHandler]
    public HookResult OnPlayerDisconnect(EventPlayerDisconnect @event, GameEventInfo info)
    {
        var player = @event.Userid;
        if (!IsRealPlayer(player))
        {
            return HookResult.Continue;
        }

        if (Config.Announcements.AnnounceDisconnect)
        {
            Broadcast(Localize("urp.announce.disconnect", player.PlayerName));
        }

        return HookResult.Continue;
    }

    [GameEventHandler]
    public HookResult OnPlayerDeath(EventPlayerDeath @event, GameEventInfo info)
    {
        if (!Config.Stats.Enabled)
        {
            return HookResult.Continue;
        }

        var victim = @event.Userid;
        if (IsRealPlayer(victim))
        {
            GetStats(victim).Deaths++;
        }

        var attacker = @event.Attacker;
        if (IsRealPlayer(attacker) && attacker.SteamID != victim?.SteamID)
        {
            var stats = GetStats(attacker);
            stats.Kills++;

            if (@event.Headshot)
            {
                stats.Headshots++;
            }
        }

        var assister = @event.Assister;
        if (IsRealPlayer(assister))
        {
            GetStats(assister).Assists++;
        }

        return HookResult.Continue;
    }

    [GameEventHandler]
    public HookResult OnRoundStart(EventRoundStart @event, GameEventInfo info)
    {
        _roundNumber++;

        var every = Config.Announcements.RulesReminderEveryRounds;
        if (every > 0 && _roundNumber % every == 0)
        {
            Broadcast(Localize("urp.rules.reminder"));
        }

        return HookResult.Continue;
    }

    [ConsoleCommand("css_rules", "Shows the server rules")]
    [CommandHelper(0, "", CommandUsage.CLIENT_AND_SERVER)]
    public void OnRulesCommand(CCSPlayerController? player, CommandInfo command)
    {
        command.ReplyToCommand(WithPrefix(Localize("urp.rules.header")));

        foreach (var line in GetRules())
        {
            command.ReplyToCommand(ChatFormat.Colorize(line));
        }
    }

    [ConsoleCommand("css_stats", "Shows your kills and deaths on the current map")]
    [CommandHelper(0, "", CommandUsage.CLIENT_ONLY)]
    public void OnStatsCommand(CCSPlayerController? player, CommandInfo command)
    {
        if (!IsRealPlayer(player))
        {
            return;
        }

        if (!Config.Stats.Enabled)
        {
            command.ReplyToCommand(WithPrefix(Localize("urp.stats.disabled")));
            return;
        }

        var stats = GetStats(player);
        command.ReplyToCommand(WithPrefix(Localize(
            "urp.stats.personal",
            stats.Kills,
            stats.Deaths,
            stats.Assists,
            stats.KillDeathRatio,
            stats.HeadshotPercentage)));
    }

    [ConsoleCommand("css_top", "Shows the best players of the current map")]
    [CommandHelper(0, "", CommandUsage.CLIENT_AND_SERVER)]
    public void OnTopCommand(CCSPlayerController? player, CommandInfo command)
    {
        if (!Config.Stats.Enabled)
        {
            command.ReplyToCommand(WithPrefix(Localize("urp.stats.disabled")));
            return;
        }

        var top = _stats.Values
            .Where(stats => stats.Kills > 0 || stats.Deaths > 0)
            .OrderByDescending(stats => stats.Kills)
            .ThenBy(stats => stats.Deaths)
            .Take(5)
            .ToList();

        if (top.Count == 0)
        {
            command.ReplyToCommand(WithPrefix(Localize("urp.stats.empty")));
            return;
        }

        command.ReplyToCommand(WithPrefix(Localize("urp.stats.top.header", Server.MapName)));

        for (var i = 0; i < top.Count; i++)
        {
            command.ReplyToCommand(Localize("urp.stats.top.line", i + 1, top[i].Name, top[i].Kills, top[i].Deaths));
        }
    }

    [ConsoleCommand("css_announce", "Sends a highlighted message to everyone")]
    [CommandHelper(1, "<message>", CommandUsage.CLIENT_AND_SERVER)]
    public void OnAnnounceCommand(CCSPlayerController? player, CommandInfo command)
    {
        if (player is not null && !AdminManager.PlayerHasPermissions(player, Config.AnnouncePermission))
        {
            command.ReplyToCommand(WithPrefix(Localize("urp.no.permission", Config.AnnouncePermission)));
            return;
        }

        var message = command.GetCommandString;
        var firstSpace = message.IndexOf(' ');
        message = firstSpace < 0 ? string.Empty : message[(firstSpace + 1)..].Trim('"', ' ');

        if (string.IsNullOrWhiteSpace(message))
        {
            command.ReplyToCommand(WithPrefix(Localize("urp.announce.usage")));
            return;
        }

        Broadcast(Localize("urp.announce.broadcast", message));

        foreach (var target in Utilities.GetPlayers().Where(IsRealPlayer))
        {
            target.PrintToCenter(ChatFormat.StripTags(message));
        }
    }

    private void SendWelcome(int slot)
    {
        var player = Utilities.GetPlayerFromSlot(slot);
        if (!IsRealPlayer(player))
        {
            return;
        }

        Reply(player, Localize("urp.welcome", player.PlayerName, Server.MapName));

        if (Config.Welcome.ShowRulesHint)
        {
            Reply(player, Localize("urp.welcome.hint"));
        }
    }

    private void TrackPlayer(CCSPlayerController player)
    {
        GetStats(player).Name = player.PlayerName;
    }

    private PlayerStats GetStats(CCSPlayerController player)
    {
        if (!_stats.TryGetValue(player.SteamID, out var stats))
        {
            stats = new PlayerStats { Name = player.PlayerName };
            _stats[player.SteamID] = stats;
        }
        else if (!string.IsNullOrEmpty(player.PlayerName))
        {
            stats.Name = player.PlayerName;
        }

        return stats;
    }

    private List<string> GetRules()
    {
        if (Config.Rules.Lines.Count > 0)
        {
            return Config.Rules.Lines;
        }

        var rules = new List<string>();
        for (var i = 1; ; i++)
        {
            var line = Localizer[$"urp.rules.line{i}"];
            if (line.ResourceNotFound)
            {
                break;
            }

            rules.Add(line.Value);
        }

        return rules;
    }

    /// <summary>Localized text with the color tags already resolved, ready to be printed.</summary>
    private string Localize(string key, params object[] args)
    {
        var localized = args.Length == 0 ? Localizer[key] : Localizer[key, args];
        return ChatFormat.Colorize(localized.ResourceNotFound ? key : localized.Value);
    }

    private string WithPrefix(string message) => $"{ChatFormat.Colorize(Config.ChatPrefix)} {message}";

    private void Broadcast(string message) => Server.PrintToChatAll(WithPrefix(message));

    private void Reply(CCSPlayerController player, string message) => player.PrintToChat(WithPrefix(message));

    private static bool IsRealPlayer([NotNullWhen(true)] CCSPlayerController? player)
        => player is not null
           && player.IsValid
           && !player.IsBot
           && !player.IsHLTV
           && player.Connected == PlayerConnectedState.Connected;
}

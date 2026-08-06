using System.Text.Json.Serialization;
using CounterStrikeSharp.API.Core;

namespace UrpEssentials;

public sealed class UrpEssentialsConfig : BasePluginConfig
{
    [JsonPropertyName("ChatPrefix")]
    public string ChatPrefix { get; set; } = "{green}[URP]{default}";

    [JsonPropertyName("Welcome")]
    public WelcomeSettings Welcome { get; set; } = new();

    [JsonPropertyName("Announcements")]
    public AnnouncementSettings Announcements { get; set; } = new();

    [JsonPropertyName("Rules")]
    public RulesSettings Rules { get; set; } = new();

    [JsonPropertyName("Stats")]
    public StatsSettings Stats { get; set; } = new();

    /// <summary>Admin flag required by <c>css_announce</c>, see CounterStrikeSharp admins.json.</summary>
    [JsonPropertyName("AnnouncePermission")]
    public string AnnouncePermission { get; set; } = "@css/chat";
}

public sealed class WelcomeSettings
{
    [JsonPropertyName("Enabled")]
    public bool Enabled { get; set; } = true;

    /// <summary>Delay before greeting a connecting player; 0 sends it on the same frame.</summary>
    [JsonPropertyName("DelaySeconds")]
    public float DelaySeconds { get; set; } = 3.0f;

    [JsonPropertyName("ShowRulesHint")]
    public bool ShowRulesHint { get; set; } = true;
}

public sealed class AnnouncementSettings
{
    [JsonPropertyName("AnnounceConnect")]
    public bool AnnounceConnect { get; set; } = true;

    [JsonPropertyName("AnnounceDisconnect")]
    public bool AnnounceDisconnect { get; set; } = true;

    /// <summary>Remind everyone about the rules every N rounds; 0 disables the reminder.</summary>
    [JsonPropertyName("RulesReminderEveryRounds")]
    public int RulesReminderEveryRounds { get; set; } = 5;
}

public sealed class RulesSettings
{
    /// <summary>Overrides the localized rules when non-empty. One chat line per entry.</summary>
    [JsonPropertyName("Lines")]
    public List<string> Lines { get; set; } = new();
}

public sealed class StatsSettings
{
    [JsonPropertyName("Enabled")]
    public bool Enabled { get; set; } = true;

    /// <summary>Show the personal kill/death summary in chat when a map ends.</summary>
    [JsonPropertyName("ShowSummaryOnMapEnd")]
    public bool ShowSummaryOnMapEnd { get; set; } = true;
}

namespace UrpEssentials;

/// <summary>Per-map counters, reset on every map change.</summary>
public sealed class PlayerStats
{
    public string Name { get; set; } = string.Empty;
    public int Kills { get; set; }
    public int Deaths { get; set; }
    public int Assists { get; set; }
    public int Headshots { get; set; }

    public double KillDeathRatio => Deaths == 0 ? Kills : Math.Round((double)Kills / Deaths, 2);

    public int HeadshotPercentage => Kills == 0 ? 0 : (int)Math.Round(Headshots * 100.0 / Kills);
}

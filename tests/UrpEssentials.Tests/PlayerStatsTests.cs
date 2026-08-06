using UrpEssentials;
using Xunit;

namespace UrpEssentials.Tests;

public class PlayerStatsTests
{
    [Fact]
    public void KillDeathRatio_WithoutDeaths_EqualsKills()
    {
        var stats = new PlayerStats { Kills = 7 };

        Assert.Equal(7, stats.KillDeathRatio);
    }

    [Fact]
    public void KillDeathRatio_IsRoundedToTwoDecimals()
    {
        var stats = new PlayerStats { Kills = 10, Deaths = 3 };

        Assert.Equal(3.33, stats.KillDeathRatio);
    }

    [Fact]
    public void HeadshotPercentage_WithoutKills_IsZero()
    {
        Assert.Equal(0, new PlayerStats { Headshots = 3 }.HeadshotPercentage);
    }

    [Fact]
    public void HeadshotPercentage_IsRounded()
    {
        var stats = new PlayerStats { Kills = 8, Headshots = 3 };

        Assert.Equal(38, stats.HeadshotPercentage);
    }
}

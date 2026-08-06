using CounterStrikeSharp.API.Modules.Utils;
using UrpEssentials;
using Xunit;

namespace UrpEssentials.Tests;

public class ChatFormatTests
{
    [Fact]
    public void Colorize_ReplacesKnownTagsWithControlCharacters()
    {
        var result = ChatFormat.Colorize("{green}hi{default}!");

        Assert.Equal($"{ChatColors.Green}hi{ChatColors.Default}!", result);
    }

    [Fact]
    public void Colorize_IsCaseInsensitive()
    {
        Assert.Equal(ChatFormat.Colorize("{Green}x"), ChatFormat.Colorize("{green}x"));
    }

    [Fact]
    public void Colorize_KeepsPlaceholdersAndUnknownTags()
    {
        var result = ChatFormat.Colorize("{0} scored {unknown} points");

        Assert.Equal("{0} scored {unknown} points", result);
    }

    [Fact]
    public void Colorize_KeepsUnbalancedBraces()
    {
        Assert.Equal("{green", ChatFormat.Colorize("{green"));
    }

    [Fact]
    public void StripTags_RemovesColorsButKeepsText()
    {
        Assert.Equal("hello {0}", ChatFormat.StripTags("{green}hello {0}{default}"));
    }
}

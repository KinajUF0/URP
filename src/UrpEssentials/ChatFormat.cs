using System.Text;
using CounterStrikeSharp.API.Modules.Utils;

namespace UrpEssentials;

/// <summary>
/// Turns human readable <c>{green}</c> style tags into the control characters CS2 chat expects,
/// so that config and language files stay editable without pasting invisible bytes.
/// </summary>
public static class ChatFormat
{
    private static readonly Dictionary<string, char> Colors = new(StringComparer.OrdinalIgnoreCase)
    {
        ["default"] = ChatColors.Default,
        ["white"] = ChatColors.White,
        ["darkred"] = ChatColors.DarkRed,
        ["green"] = ChatColors.Green,
        ["lightyellow"] = ChatColors.LightYellow,
        ["lightblue"] = ChatColors.LightBlue,
        ["olive"] = ChatColors.Olive,
        ["lime"] = ChatColors.Lime,
        ["red"] = ChatColors.Red,
        ["lightpurple"] = ChatColors.LightPurple,
        ["purple"] = ChatColors.Purple,
        ["grey"] = ChatColors.Grey,
        ["gray"] = ChatColors.Grey,
        ["yellow"] = ChatColors.Yellow,
        ["gold"] = ChatColors.Gold,
        ["silver"] = ChatColors.Silver,
        ["blue"] = ChatColors.Blue,
        ["darkblue"] = ChatColors.DarkBlue,
        ["bluegrey"] = ChatColors.BlueGrey,
        ["magenta"] = ChatColors.Magenta,
        ["lightred"] = ChatColors.LightRed,
        ["orange"] = ChatColors.Orange,
    };

    public static string Colorize(string message)
    {
        if (string.IsNullOrEmpty(message) || !message.Contains('{'))
        {
            return message;
        }

        var result = new StringBuilder(message.Length);
        var index = 0;

        while (index < message.Length)
        {
            var open = message.IndexOf('{', index);
            if (open < 0)
            {
                result.Append(message, index, message.Length - index);
                break;
            }

            var close = message.IndexOf('}', open + 1);
            if (close < 0)
            {
                result.Append(message, index, message.Length - index);
                break;
            }

            result.Append(message, index, open - index);

            var tag = message[(open + 1)..close];
            if (Colors.TryGetValue(tag, out var color))
            {
                result.Append(color);
            }
            else
            {
                result.Append(message, open, close - open + 1);
            }

            index = close + 1;
        }

        return result.ToString();
    }

    /// <summary>Strips color tags for destinations that cannot render them, such as center text.</summary>
    public static string StripTags(string message)
    {
        if (string.IsNullOrEmpty(message) || !message.Contains('{'))
        {
            return message;
        }

        var result = new StringBuilder(message.Length);
        var index = 0;

        while (index < message.Length)
        {
            var open = message.IndexOf('{', index);
            if (open < 0)
            {
                result.Append(message, index, message.Length - index);
                break;
            }

            var close = message.IndexOf('}', open + 1);
            if (close < 0)
            {
                result.Append(message, index, message.Length - index);
                break;
            }

            result.Append(message, index, open - index);

            if (!Colors.ContainsKey(message[(open + 1)..close]))
            {
                result.Append(message, open, close - open + 1);
            }

            index = close + 1;
        }

        return result.ToString();
    }
}

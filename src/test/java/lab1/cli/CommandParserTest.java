package lab1.cli;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class CommandParserTest {

    @Test
    void parse_simple_and_args() {
        CommandParser p = new CommandParser();
        ParsedCommand pc = p.parse("show 1:5");
        assertEquals("show", pc.name());
        assertEquals(List.of("1:5"), pc.args());
    }

    @Test
    void parse_quotes_as_single_arg() {
        CommandParser p = new CommandParser();
        ParsedCommand pc = p.parse("append \"hello world\"");
        assertEquals("append", pc.name());
        assertEquals(List.of("hello world"), pc.args());
    }

    @Test
    void missing_quote_should_error() {
        CommandParser p = new CommandParser();
        assertThrows(IllegalArgumentException.class, () -> p.parse("append \"oops"));
    }
}

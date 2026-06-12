package com.itsm.dsl.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Factory for creating DSL parsers.
 * <p>
 * Tries the JavaCC-generated {@link ItsmParser} first for strict
 * validation.  Falls back to the {@link RegexFallbackParser} if the
 * JavaCC parser is unavailable OR if it fails to parse (since the
 * JavaCC grammar covers a subset of the full DSL syntax).
 * </p>
 */
public final class ParserFactory {

    private static final Logger log = LoggerFactory.getLogger(ParserFactory.class);

    private ParserFactory() {}

    /** Parses DSL source text and returns the AST or errors. */
    public static ParseResult parse(String source) {
        if (source == null || source.isBlank()) {
            return ParseResult.failure("Source is empty");
        }
        // Try JavaCC parser first for strict validation
        try {
            ParseResult result = ItsmParser.parse(source);
            if (result.success()) return result;
            log.debug("JavaCC parser rejected input — falling back to regex parser");
        } catch (NoClassDefFoundError e) {
            log.debug("JavaCC parser not on classpath");
        } catch (Exception e) {
            log.debug("JavaCC parser error: {} — using regex fallback", e.getMessage());
        }
        // Fall back to regex parser which handles full DSL syntax
        return RegexFallbackParser.parse(source);
    }
}

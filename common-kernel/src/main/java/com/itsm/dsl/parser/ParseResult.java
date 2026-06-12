package com.itsm.dsl.parser;

import com.itsm.dsl.ast.AstNode;

import java.util.Collections;
import java.util.List;

public record ParseResult(boolean success, AstNode.DslScript script, List<String> errors) {

    public static ParseResult success(AstNode.DslScript script) {
        return new ParseResult(true, script, Collections.emptyList());
    }

    public static ParseResult failure(String error) {
        return new ParseResult(false,
                new AstNode.DslScript(Collections.emptyList()), List.of(error));
    }

    public static ParseResult failure(List<String> errors) {
        return new ParseResult(false,
                new AstNode.DslScript(Collections.emptyList()), List.copyOf(errors));
    }

    public boolean hasErrors() { return !success; }
}

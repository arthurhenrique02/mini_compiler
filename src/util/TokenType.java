package util;

public enum TokenType {
	// Identifiers and literals
	IDENTIFIER,
	NUMBER,
	SEMICOLON,  // ;

	// Mathematical operators
	PLUS,       // +
	MINUS,      // -
	MULTIPLY,   // *
	DIVIDE,     // /

	// Assignment
	ASSIGN,     // =

	// Relational operators
	GREATER,        // >
	GREATER_EQUAL,  // >=
	LESS,           // <
	LESS_EQUAL,     // <=
	NOT_EQUAL,      // !=
	EQUAL,          // ==

	// Parentheses
	LPAREN,     // (
	RPAREN,     // )

	// Reserved words
	INT,
	FLOAT,
	PRINT,
	IF,
	ELSE,

	// Special
	ERROR,
	EOF;
}

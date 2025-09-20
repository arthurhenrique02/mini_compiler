package lexical;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import util.TokenType;

public class Scanner {
	private int state;
	private char[] sourceCode;
	private int pos;
	private boolean foundLParen = false;
	Set<Character> invalidChars = Set.of('@', '`', '´', 'ç', '¨');

	// Reserved words table
	private static final Map<String, TokenType> RESERVED_WORDS = new HashMap<>();
	static {
		RESERVED_WORDS.put("int", TokenType.INT);
		RESERVED_WORDS.put("float", TokenType.FLOAT);
		RESERVED_WORDS.put("print", TokenType.PRINT);
		RESERVED_WORDS.put("if", TokenType.IF);
		RESERVED_WORDS.put("else", TokenType.ELSE);
	}
	
	public Scanner(String filename) {
		try {
			String content = new String(Files.readAllBytes(Paths.get(filename)), StandardCharsets.UTF_8);
			sourceCode = content.toCharArray();
			pos = 0;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public Token nextToken() {
		char currentChar;
		String content = "";
		state = 0;

		while (true) {
			if(isEoF()) {
				if (foundLParen) {
					foundLParen = false;
					return new Token(TokenType.ERROR, "Missing closing parenthesis");
				}
				return null;
			}
			currentChar = nextChar();

			switch(state) {
			case 0 -> {
						if (currentChar == ';')  return new Token(TokenType.SEMICOLON, ";");
						else if (currentChar == '#') {
							// Single line comment
							while (!isEoF() && currentChar != '\n') {
								currentChar = nextChar();
							}
						}
						else if(isLetter(currentChar)) {
							content+=currentChar;
							state = 1;
						} else if (isDigit(currentChar)) {
							content += currentChar;
							state = 3;
						} else if (isMathOperator(currentChar)) {
							content += currentChar;
							state = 5;
						} else if (isRelOperator(currentChar)) {
							content += currentChar;
							state = 7;	
						} else if (currentChar == '(') {
							foundLParen = true;
							return new Token(TokenType.LPAREN,	 "(");
						} else if (currentChar == ')') {
							if (!foundLParen) {
								return new Token(TokenType.ERROR, "Unmatched closing parenthesis");
							}
							foundLParen = false;
							return new Token(TokenType.RPAREN, ")");
						} else if (invalidChars.contains(currentChar)) {
							return new Token(TokenType.ERROR, currentChar + " is not a valid character");
						} 
                    }
			case 1 -> {
                            if(isLetter(currentChar) || isDigit(currentChar)) {
                                content += currentChar;
                                state = 1;
                            } else {
								back();
                                state = 2;
                            }
                        }
			case 2 -> {
							back();
							if(RESERVED_WORDS.containsKey(content)) {
								return new Token(RESERVED_WORDS.get(content), content);
							}
							return new Token(TokenType.IDENTIFIER, content);
						}
			case 3 -> {
                            if(currentChar == '.') {
								// is float
								content += currentChar;
                                state = 4;
								break;
							} else if (isLetter(currentChar)) {
								content += currentChar;
								return new Token(TokenType.ERROR, content + " is not a valid number");
                            } else if (!isDigit(currentChar)) {
								back();
								return new Token(TokenType.NUMBER, content);
							}
							content += currentChar;
							state = 3;
                        }
			case 4 -> {
							if (isLetter(currentChar)) {
								content += currentChar;
								return new Token(TokenType.ERROR, content + " is not a valid float");
							} else if (!isDigit(currentChar)) {
								if (isValidFloat(content)) {
									back();
									return new Token(TokenType.NUMBER, content);
								} else {
									back();
									return new Token(TokenType.ERROR, content + " is not a valid float");
								}
							}
							content += currentChar;
							state = 4;
                        }
			case 5 -> {
						back();
						switch (content.charAt(0)) {
							case '+':
								return new Token(TokenType.PLUS, "+");
							case '-':
								return new Token(TokenType.MINUS, "-");
							case '*':
								if (content.charAt(0) == '/') {
									// Start of a multi-line comment
									state = 6;
									content = "";
									break;
								}
								return new Token(TokenType.MULTIPLY, "*");
							case '/':
								if (currentChar == '*') {
									// Start of a multi-line comment
									state = 6;
									content = "";
									break;
								}
								return new Token(TokenType.DIVIDE, "/");
						}
				}
			case 6 -> {
						// Inside multi-line comment
						if (currentChar == '*' && !isEoF() && nextChar() == '/') {
							// End of multi-line comment
							state = 0;
							content = "";
						} else if (isEoF()) return new Token(TokenType.ERROR, content + " comment not closed");
					}
			case 7 -> {
						switch (content.charAt(0)) {
							case '=':
								if (currentChar == '=') {
									content += currentChar;
									return new Token(TokenType.EQUAL, content);
								} else {
									back();
									return new Token(TokenType.ASSIGN, content);
								}
							case '>':
								if (currentChar == '=') {
									content += currentChar;
									return new Token(TokenType.GREATER_EQUAL, content);
								} else {
									back();
									return new Token(TokenType.GREATER, content);
								}
							case '<':
								if (currentChar == '=') {
									content += currentChar;
									return new Token(TokenType.LESS_EQUAL, content);
								} else {
									back();
									return new Token(TokenType.LESS, content);
								}
							case '!':
								if (currentChar == '=') {
									content += currentChar;
									return new Token(TokenType.NOT_EQUAL, content);
								} else {
									return new Token(TokenType.ERROR, content + " is not a valid operator");
								}
						}
					}
			}
		}
	}

	private boolean isAssign() {
		return nextChar() == '=';
	}

	private boolean isValidFloat(String s) {
		return s.matches("((\\d*)\\.)?(\\d)+");
	}

	private boolean isLetter(char c) {
		return (c>='a' && c <= 'z') || (c>='A' && c <= 'Z');		
	}
	
	private boolean isDigit(char c) {
		return c >= '0' && c <= '9';
	}
	
	private boolean isMathOperator(char c) {
		return c == '+' || c == '-' || c == '*' || c == '/';
	}
	
	private boolean isRelOperator(char c) {
		return c == '>' || c == '<' || c == '=' || c == '!';
	}
	
	private char nextChar() {
		return sourceCode[pos++];
	}
	
	private void back() {
		pos--;
	}
	
	private boolean isEoF() {
		return pos >= sourceCode.length;
	}
	
}

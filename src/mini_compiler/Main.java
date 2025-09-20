package mini_compiler;

import lexical.Scanner;
import lexical.Token;

/*
 * GRUPO: 
 *	Arthur Henrique Lima Nascimento de Oliveira
 * 		RGM: 31749755
 *  João Victor de Abrantes Cavalcanti Trajano
 * 		RGM: 31342345
 * 
 */

public class Main {
	
	public static void main(String[] args) {
		Scanner sc = new Scanner("programa.mc");
		Token tk;
		do {
			tk = sc.nextToken();
			System.out.println(tk);
		} while (tk!=null);
	}

}

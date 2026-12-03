package sigedan.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

// le o que o usuario digita e ja trata os erros

public class Entrada {

	public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private static final Scanner teclado = new Scanner(System.in);

	public static String lerTexto(String mensagem) {
		while (true) {
			System.out.print(mensagem);
			String texto = teclado.nextLine().trim();
			if (!texto.isEmpty()) {
				return texto;
			}
			System.out.println("Campo obrigatório.");
		}
	}

	/** Retorna null quando o usuário só aperta Enter. */
	public static String lerTextoOpcional(String mensagem) {
		System.out.print(mensagem);
		String texto = teclado.nextLine().trim();
		return texto.isEmpty() ? null : texto;
	}

	public static int lerInt(String mensagem) {
		while (true) {
			System.out.print(mensagem);
			try {
				return Integer.parseInt(teclado.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Digite um número inteiro.");
			}
		}
	}

	/** Retorna null quando o usuário só aperta Enter. */
	public static Integer lerIntOpcional(String mensagem) {
		while (true) {
			System.out.print(mensagem);
			String texto = teclado.nextLine().trim();
			if (texto.isEmpty()) {
				return null;
			}
			try {
				return Integer.valueOf(texto);
			} catch (NumberFormatException e) {
				System.out.println("Digite um número inteiro ou Enter para pular.");
			}
		}
	}

	public static double lerDouble(String mensagem) {
		while (true) {
			System.out.print(mensagem);
			try {
				return Double.parseDouble(teclado.nextLine().trim().replace(',', '.'));
			} catch (NumberFormatException e) {
				System.out.println("Digite um número (ex.: 1500.50).");
			}
		}
	}

	/** Retorna null quando o usuário só aperta Enter. */
	public static Double lerDoubleOpcional(String mensagem) {
		while (true) {
			System.out.print(mensagem);
			String texto = teclado.nextLine().trim();
			if (texto.isEmpty()) {
				return null;
			}
			try {
				return Double.valueOf(texto.replace(',', '.'));
			} catch (NumberFormatException e) {
				System.out.println("Digite um número ou Enter para pular.");
			}
		}
	}

	public static LocalDate lerData(String mensagem) {
		while (true) {
			System.out.print(mensagem + " (dd/MM/aaaa): ");
			try {
				return LocalDate.parse(teclado.nextLine().trim(), FORMATO_DATA);
			} catch (DateTimeParseException e) {
				System.out.println("Data inválida.");
			}
		}
	}

	public static boolean confirmar(String mensagem) {
		System.out.print(mensagem + " (s/n): ");
		return teclado.nextLine().trim().equalsIgnoreCase("s");
	}

}

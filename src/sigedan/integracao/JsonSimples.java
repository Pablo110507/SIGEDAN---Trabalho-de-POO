package sigedan.integracao;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Leitura mínima de JSON, só para o que as APIs usadas devolvem
 * (assim o projeto não precisa de nenhuma biblioteca extra).
 */
public class JsonSimples {

	/**
	 * Devolve os itens de uma lista simples, ex.: "data":["2023-10-01","2023-10-02"].
	
	 */
	public static List<String> lerLista(String json, String chave) {
		List<String> itens = new ArrayList<String>();
		Pattern padrao = Pattern.compile("\"" + Pattern.quote(chave) + "\"\\s*:\\s*\\[([^\\]]*)\\]");
		Matcher m = padrao.matcher(json);
		if (m.find()) {
			String conteudo = m.group(1).trim();
			if (!conteudo.isEmpty()) {
				for (String parte : conteudo.split(",")) {
					itens.add(parte.trim().replace("\"", ""));
				}
			}
		}
		return itens;
	}

	/** Converte sequências como á no caractere correspondente. */
	public static String desescapar(String texto) {
		StringBuilder sb = new StringBuilder();
		int i = 0;
		while (i < texto.length()) {
			char c = texto.charAt(i);
			if (c == '\\' && i + 5 < texto.length() && texto.charAt(i + 1) == 'u') {
				sb.append((char) Integer.parseInt(texto.substring(i + 2, i + 6), 16));
				i += 6;
			} else if (c == '\\' && i + 1 < texto.length()) {
				sb.append(texto.charAt(i + 1));
				i += 2;
			} else {
				sb.append(c);
				i++;
			}
		}
		return sb.toString();
	}

}

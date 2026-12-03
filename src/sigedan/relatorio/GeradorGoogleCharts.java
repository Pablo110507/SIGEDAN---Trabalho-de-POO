package sigedan.relatorio;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;

import sigedan.dto.GraficoDTO;
import sigedan.util.SigedanException;

/**
 * Recebe os dados preparados pelo Java (GraficoDTO), monta uma página HTML com o
 * Google Charts e abre no navegador(tentar fazer abrir automaticamente).
 */
public class GeradorGoogleCharts {
	
	// Google charts é tipo uma biblioteca para o JavaScript, então o java gera uma pagina HTML
	// Com os dados que foram populados através das API's

	/** Gera o HTML, grava o arquivo e abre no navegador. */
	public File exibir(GraficoDTO grafico) throws SigedanException {
		File arquivo = salvar(grafico, "grafico_sigedan.html");
		abrirNoNavegador(arquivo);
		return arquivo;
	}

	public File salvar(GraficoDTO grafico, String nomeArquivo) throws SigedanException {
		File arquivo = new File(nomeArquivo);
		try {
			Files.write(arquivo.toPath(), gerarHtml(grafico).getBytes(StandardCharsets.UTF_8));
		} catch (IOException e) {
			throw new SigedanException("Não foi possível gravar o gráfico: " + e.getMessage(), e);
		}
		return arquivo;
	}

	public String gerarHtml(GraficoDTO g) {
		StringBuilder html = new StringBuilder();
		html.append("<!DOCTYPE html>\n<html lang=\"pt-BR\">\n<head>\n<meta charset=\"UTF-8\">\n");
		html.append("<title>").append(escaparHtml(g.getTitulo())).append("</title>\n");
		html.append("<script src=\"https://www.gstatic.com/charts/loader.js\"></script>\n");
		html.append("<style>\n");
		html.append("body{font-family:Arial,sans-serif;margin:0;background:#f3f5f7;color:#1d2b36}\n");
		html.append("header{background:#12394d;color:#fff;padding:18px 28px}\n");
		html.append("header h1{margin:0;font-size:22px}\n");
		html.append("main{max-width:1100px;margin:24px auto;padding:0 16px}\n");
		html.append(".cartao{background:#fff;border-radius:8px;padding:16px;box-shadow:0 1px 3px rgba(0,0,0,.2)}\n");
		html.append("#grafico{width:100%;height:520px}\n");
		html.append(".resumo{margin-top:14px;font-size:16px}\n");
		html.append("</style>\n</head>\n<body>\n");
		html.append("<header><h1>SIGEDAN - ").append(escaparHtml(g.getTitulo())).append("</h1></header>\n");
		html.append("<main><div class=\"cartao\"><div id=\"grafico\"></div>\n");
		if (g.getResumo() != null) {
			html.append("<p class=\"resumo\">").append(escaparHtml(g.getResumo())).append("</p>\n");
		}
		html.append("</div></main>\n<script>\n");
		html.append("google.charts.load('current', {packages: ['corechart']});\n");
		html.append("google.charts.setOnLoadCallback(desenhar);\n");
		html.append("window.addEventListener('resize', desenhar);\n");
		html.append("function desenhar() {\n");
		html.append("  var dados = google.visualization.arrayToDataTable(").append(tabelaEmJs(g)).append(");\n");
		html.append("  var opcoes = {chartArea:{width:'80%',height:'75%'},legend:{position:'bottom'}");
		if (g.getOpcoes() != null && !g.getOpcoes().isEmpty()) {
			html.append(",").append(g.getOpcoes());
		}
		html.append("};\n");
		html.append("  new google.visualization.").append(g.getTipo())
				.append("(document.getElementById('grafico')).draw(dados, opcoes);\n");
		html.append("}\n</script>\n</body>\n</html>\n");
		return html.toString();
		
		//gerador do html
	}


	private String tabelaEmJs(GraficoDTO g) {
		StringBuilder js = new StringBuilder("[[");
		List<String> colunas = g.getColunas();
		for (int i = 0; i < colunas.size(); i++) {
			if (i > 0) {
				js.append(",");
			}
			js.append(textoJs(colunas.get(i)));
		}
		js.append("]");
		for (Object[] linha : g.getLinhas()) {
			js.append(",[");
			for (int i = 0; i < linha.length; i++) {
				if (i > 0) {
					js.append(",");
				}
				js.append(valorJs(linha[i]));
			}
			js.append("]");
		}
		return js.append("]").toString();
	}

	private String valorJs(Object valor) {
		if (valor == null) {
			return "null";
		}
		if (valor instanceof Double || valor instanceof Float) {
			return String.format(Locale.US, "%.2f", ((Number) valor).doubleValue());
		}
		if (valor instanceof Number) {
			return valor.toString();
		}
		return textoJs(valor.toString());
	}

	private String textoJs(String texto) {
		String limpo = texto.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ").replace("\r", " ")
				.replace("</", "<\\/");
		return "'" + limpo + "'";
	}

	private String escaparHtml(String texto) {
		return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	private void abrirNoNavegador(File arquivo) {
		try {
			if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
				Desktop.getDesktop().browse(arquivo.toURI());
				return;
			}
		} catch (IOException e) {
			// cai na mensagem abaixo
		}
		System.out.println("Abra este arquivo no navegador: " + arquivo.getAbsolutePath());
	}

}

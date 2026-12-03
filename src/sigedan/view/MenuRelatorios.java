package sigedan.view;

import java.io.File;
import java.util.Locale;

import sigedan.bo.RelatorioBO;
import sigedan.dto.CategoriaDesastre;
import sigedan.dto.GraficoDTO;
import sigedan.relatorio.GeradorGoogleCharts;
import sigedan.util.Entrada;
import sigedan.util.SigedanException;

/**
 * Relatórios e dashboard: o usuário escolhe um relatório, o Java consulta o MySQL,
 * mostra a tabela no console e abre o gráfico do Google Charts no navegador.
 */
public class MenuRelatorios {

	private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

	private RelatorioBO bo = new RelatorioBO();
	private GeradorGoogleCharts gerador = new GeradorGoogleCharts();

	public void executar() {
		int opcao;
		do {
			System.out.println("\n--- RELATÓRIOS E GRÁFICOS ---");
			System.out.println("1 - Municípios do Alto Vale com mais enchentes");
			System.out.println("2 - Evolução anual das enchentes");
			System.out.println("3 - Municípios com maiores prejuízos");
			System.out.println("4 - Pessoas afetadas por município");
			System.out.println("5 - Comparação entre estados (enchentes)");
			System.out.println("6 - Comparação entre estados (todos os desastres)");
			System.out.println("7 - Frequência por tipo de desastre");
			System.out.println("0 - Voltar");
			opcao = Entrada.lerInt("Opção: ");
			try {
				switch (opcao) {
				case 1:
					mostrar(bo.rankingEnchentes(10));
					break;
				case 2:
					mostrar(bo.evolucaoAnual());
					break;
				case 3:
					mostrar(bo.prejuizos(10));
					break;
				case 4:
					mostrar(bo.pessoasAfetadas(10));
					break;
				case 5:
					mostrar(bo.comparacaoEstados(CategoriaDesastre.HIDROLOGICO));
					break;
				case 6:
					mostrar(bo.comparacaoEstados(null));
					break;
				case 7:
					mostrar(bo.frequenciaPorTipo());
					break;
				case 0:
					break;
				default:
					System.out.println("Opção inválida.");
				}
			} catch (SigedanException e) {
				System.out.println("Erro: " + e.getMessage());
			}
		} while (opcao != 0);
	}

	/** Mostra os resultados no console e abre o gráfico no navegador. */
	private void mostrar(GraficoDTO grafico) throws SigedanException {
		System.out.println("\n" + grafico.getTitulo());
		StringBuilder cabecalho = new StringBuilder();
		for (String coluna : grafico.getColunas()) {
			cabecalho.append(String.format("%-28s", coluna));
		}
		System.out.println(cabecalho);
		for (Object[] linha : grafico.getLinhas()) {
			StringBuilder texto = new StringBuilder();
			for (Object valor : linha) {
				if (valor instanceof Double) {
					texto.append(String.format(PT_BR, "%-28.2f", valor));
				} else {
					texto.append(String.format("%-28s", valor));
				}
			}
			System.out.println(texto);
		}
		if (grafico.getResumo() != null) {
			System.out.println("\n" + grafico.getResumo());
		}
		File arquivo = gerador.exibir(grafico);
		System.out.println("\nGráfico gerado em " + arquivo.getAbsolutePath());
	}

}
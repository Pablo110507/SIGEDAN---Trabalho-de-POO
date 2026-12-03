package sigedan.view;

import sigedan.util.Entrada;

public class MenuPrincipal {

	private MenuCadastros menuCadastros = new MenuCadastros();
	private MenuOcorrencias menuOcorrencias = new MenuOcorrencias();
	private MenuClimatico menuClimatico = new MenuClimatico();
	private MenuIntegracoes menuIntegracoes = new MenuIntegracoes();
	private MenuRelatorios menuRelatorios = new MenuRelatorios();

	public void executar() {
		int opcao;
		do {
			System.out.println("\n=====================================================");
			System.out.println(" SIGEDAN - Sistema de Gerenciamento e Análise de");
			System.out.println(" Desastres Naturais (foco: enchentes no Alto Vale)");
			System.out.println("=====================================================");
			System.out.println("1 - Cadastros (estados, municípios, tipos, fontes)");
			System.out.println("2 - Ocorrências");
			System.out.println("3 - Dados climáticos");
			System.out.println("4 - Integrações com APIs externas");
			System.out.println("5 - Relatórios e gráficos (Google Charts)");
			System.out.println("0 - Sair");
			opcao = Entrada.lerInt("Opção: ");
			switch (opcao) {
			case 1:
				menuCadastros.executar();
				break;
			case 2:
				menuOcorrencias.executar();
				break;
			case 3:
				menuClimatico.executar();
				break;
			case 4:
				menuIntegracoes.executar();
				break;
			case 5:
				menuRelatorios.executar();
				break;
			case 0:
				System.out.println("Encerrando o SIGEDAN.");
				break;
			default:
				System.out.println("Opção inválida.");
			}
		} while (opcao != 0);
	}

}

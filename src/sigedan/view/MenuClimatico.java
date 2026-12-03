package sigedan.view;

import sigedan.bo.DadoClimaticoBO;
import sigedan.dto.DadoClimaticoDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.util.Entrada;
import sigedan.util.SigedanException;

/**
 * Dados climáticos: consulta da chuva importada da API Open Meteo (no menu Integrações).
 */
public class MenuClimatico {

	private DadoClimaticoBO bo = new DadoClimaticoBO();

	public void executar() {
		int opcao;
		do {
			System.out.println("\n--- DADOS CLIMÁTICOS ---");
			System.out.println("1 - Listar últimas medições de um município");
			System.out.println("0 - Voltar");
			opcao = Entrada.lerInt("Opção: ");
			try {
				switch (opcao) {
				case 1:
					listar();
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

	private void listar() throws SigedanException {
		MunicipioDTO municipio = Seletor.escolherMunicipio();
		if (municipio == null) {
			return;
		}
		System.out.printf("%-11s %14s%n", "Data", "Chuva (mm)");
		// essa saida no system.out é estranha mas basicamente funciona assim:
		//% entra um valor, -alinha á esquerda, o valor 11 ocupa 11 espaços, s é uma string/texto
		for (DadoClimaticoDTO d : bo.listarPorMunicipio(municipio.getId(), 30)) {
			System.out.printf("%-11s %14s%n", d.getData().format(Entrada.FORMATO_DATA),
					d.getPrecipitacaoMm() == null ? "-" : String.format("%.1f", d.getPrecipitacaoMm()));
		}
	}

	// throws serve pra declarar uma ou mais exceções durante a execução, ele transfere o erro para quem chamou o método	
}
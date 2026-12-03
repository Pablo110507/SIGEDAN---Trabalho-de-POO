package sigedan.view;

import java.io.File;

import sigedan.bo.ImportacaoS2idBO;
import sigedan.bo.IntegracaoBO;
import sigedan.dto.ResumoImportacaoDTO;
import sigedan.bo.MunicipioBO;
import sigedan.util.Entrada;
import sigedan.util.SigedanException;

/**
 * Coleta de dados em fontes externas
 */
public class MenuIntegracoes {

	private IntegracaoBO bo = new IntegracaoBO();
	private ImportacaoS2idBO importacaoBO = new ImportacaoS2idBO();

	public void executar() {
		int opcao;
		do {
			System.out.println("\n--- INTEGRAÇÕES (APIs externas) ---");
			System.out.println("1 - Importar estados (IBGE)");
			System.out.println("2 - Importar municípios de um estado (IBGE)");
			System.out.println("3 - Buscar coordenadas dos municípios do Alto Vale (Open-Meteo)");
			System.out.println("4 - Importar chuva histórica do Alto Vale (Open-Meteo)");
			System.out.println("5 - Importar ocorrências do S2iD (arquivo CSV da Defesa Civil Nacional)");
			System.out.println("0 - Voltar");
			opcao = Entrada.lerInt("Opção: ");
			try {
				switch (opcao) {
				case 1:
					System.out.println(bo.importarEstados() + " estado(s) importado(s).");
					break;
				case 2:
					String sigla = Entrada.lerTexto("Sigla do estado (ex.: SC): ").toUpperCase();
					System.out.println(bo.importarMunicipios(sigla) + " município(s) importado(s).");
					break;
				case 3:
					System.out.println("Buscando coordenadas...");
					System.out.println(bo.buscarCoordenadas(MunicipioBO.ALTO_VALE) + " município(s) atualizado(s).");
					break;
				case 4:
					int anoInicial = Entrada.lerInt("Ano inicial: ");
					int anoFinal = Entrada.lerInt("Ano final: ");
					System.out.println("Importando chuva (pode demorar alguns minutos)...");
					System.out.println(bo.importarChuva(MunicipioBO.ALTO_VALE, anoInicial, anoFinal)
							+ " medição(ões) gravada(s).");
					break;
				case 5:
					importarS2id();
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

	private void importarS2id() throws SigedanException {
		String caminho = Entrada.lerTexto("Caminho do arquivo s2id_master_2013_2025.csv: ");
		String sigla = Entrada.lerTextoOpcional("Sigla do estado (Enter para importar todos): ");
		System.out.println("Importar ocorrências do S2iD substitui as que já vieram dessa fonte.");
		if (!Entrada.confirmar("Continuar")) {
			return;
		}
		System.out.println("Importando (pode levar alguns segundos)...");
		ResumoImportacaoDTO resumo = importacaoBO.importar(new File(caminho.trim()), sigla);
		System.out.println(resumo);
	}

}

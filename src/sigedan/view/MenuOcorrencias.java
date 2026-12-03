package sigedan.view;

import java.util.List;

import sigedan.bo.OcorrenciaBO;
import sigedan.dto.EnchenteDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.dto.OcorrenciaDTO;
import sigedan.util.Entrada;
import sigedan.util.SigedanException;

/**
 * Registro e gerenciamento das ocorrências de desastres (impactos sociais e econômicos, pois nenhuma api me trouxe esses dados).
 */
public class MenuOcorrencias {

	private OcorrenciaBO bo = new OcorrenciaBO();

	public void executar() {
		int opcao;
		do {
			System.out.println("\n--- OCORRÊNCIAS ---");
			System.out.println("1 - Listar últimas 20 ocorrências");
			System.out.println("2 - Consultar ocorrência por código");
			System.out.println("3 - Listar ocorrências de um município");
			System.out.println("0 - Voltar");
			opcao = Entrada.lerInt("Opção: ");
			try {
				switch (opcao) {
				case 1:
					imprimirTabela(bo.listarUltimas(20));
					break;
				case 2:
					consultar();
					break;
				case 3:
					listarPorMunicipio();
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


	private void consultar() throws SigedanException {
		OcorrenciaDTO o = bo.buscarPorId(Entrada.lerInt("Código da ocorrência: "));
		if (o == null) {
			System.out.println("Ocorrência não encontrada.");
			return;
		}
		System.out.println("Código: " + o.getId());
		System.out.println("Município: " + o.getMunicipio().getNome() + "/" + o.getMunicipio().getEstado().getSigla());
		System.out.println("Tipo: " + o.getTipo().getNome());
		System.out.println("Data: " + o.getData().format(Entrada.FORMATO_DATA));
		System.out.println("Gravidade: " + o.getGravidade().getDescricao());
		System.out.println("Mortos: " + o.getMortos() + " | Feridos: " + o.getFeridos() + " | Desalojados: "
				+ o.getDesalojados() + " | Desabrigados: " + o.getDesabrigados());
		System.out.printf("Prejuízo público: R$ %,.2f | privado: R$ %,.2f | total: R$ %,.2f%n",
				o.getPrejuizoPublico(), o.getPrejuizoPrivado(), o.getPrejuizoTotal());
		if (o instanceof EnchenteDTO) {
			EnchenteDTO e = (EnchenteDTO) o;
			System.out.println("Precipitação: " + (e.getPrecipitacaoMm() == null ? "não informada" : e.getPrecipitacaoMm() + " mm"));
			System.out.println("Nível do rio: " + (e.getNivelRioM() == null ? "não informado" : e.getNivelRioM() + " m"));
		}
		System.out.println("Fonte: " + (o.getFonte() == null ? "não informada" : o.getFonte().getNome()));
		System.out.println("Observação: " + (o.getObservacao() == null ? "-" : o.getObservacao()));
	}

	private void listarPorMunicipio() throws SigedanException {
		MunicipioDTO municipio = Seletor.escolherMunicipio();
		if (municipio != null) {
			imprimirTabela(bo.listarPorMunicipio(municipio.getId()));
		}
	}


	private void imprimirTabela(List<OcorrenciaDTO> lista) {
		if (lista.isEmpty()) {
			System.out.println("Nenhuma ocorrência encontrada.");
			return;
		}
		System.out.printf("%-5s %-11s %-22s %-14s %-9s %7s %9s %16s%n", "Cód", "Data", "Município", "Tipo",
				"Gravidade", "Mortos", "Afetados", "Prejuízo (R$)");
		//Imprime o cabeçalho da tabela. Cada % é uma coluna que recebe um valor, na ordem.
		//O número é a largura da coluna e o "-" alinha à esquerda (sem ele, alinha à direita).
		//%n pula a linha. As linhas de dados usam o mesmo molde, por isso tudo fica alinhado.
		for (OcorrenciaDTO o : lista) {
			System.out.printf("%-5d %-11s %-22s %-14s %-9s %7d %9d %,16.2f%n", o.getId(),
					o.getData().format(Entrada.FORMATO_DATA), cortar(o.getMunicipio().getNome(), 22),
					cortar(o.getTipo().getNome(), 14), o.getGravidade().getDescricao(), o.getMortos(),
					o.getTotalAfetados(), o.getPrejuizoTotal());
		}
	}

	private String cortar(String texto, int tamanho) {
		return texto.length() <= tamanho ? texto : texto.substring(0, tamanho);
	}

}

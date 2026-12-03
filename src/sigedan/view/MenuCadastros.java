package sigedan.view;

import sigedan.bo.EstadoBO;
import sigedan.bo.FonteDadosBO;
import sigedan.bo.MunicipioBO;
import sigedan.bo.TipoDesastreBO;
import sigedan.dto.EstadoDTO;
import sigedan.dto.FonteDadosDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.dto.TipoDesastreDTO;
import sigedan.util.Entrada;
import sigedan.util.SigedanException;

/**
 * Cadastros: consulta de estados, municípios, tipos de desastre e fontes de dados.
 * Estados, municípios e tipos vêm das importações (IBGE e S2iD), por isso aqui só são listados.
 */
public class MenuCadastros {

	private EstadoBO estadoBO = new EstadoBO();
	private MunicipioBO municipioBO = new MunicipioBO();
	private TipoDesastreBO tipoBO = new TipoDesastreBO();
	private FonteDadosBO fonteBO = new FonteDadosBO();

	public void executar() {
		int opcao;
		do {
			System.out.println("\n--- CADASTROS ---");
			System.out.println("1 - Listar estados");
			System.out.println("2 - Listar municípios de um estado");
			System.out.println("3 - Listar tipos de desastre");
			System.out.println("4 - Listar fontes de dados");
			System.out.println("0 - Voltar");
			opcao = Entrada.lerInt("Opção: ");
			try {
				switch (opcao) {
				case 1:
					listarEstados();
					break;
				case 2:
					listarMunicipios();
					break;
				case 3:
					listarTipos();
					break;
				case 4:
					listarFontes();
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

	private void listarEstados() throws SigedanException {
		for (EstadoDTO e : estadoBO.listar()) {
			System.out.println(e.getId() + " - " + e.getSigla() + " - " + e.getNome());
		}
	}

	private void listarMunicipios() throws SigedanException {
		String sigla = Entrada.lerTexto("Sigla do estado: ");
		for (MunicipioDTO m : municipioBO.listarPorEstado(sigla)) {
			System.out.println(m.getId() + " - " + m.getNome()
					+ (m.getRegiao() == null ? "" : " [" + m.getRegiao() + "]")
					+ (m.getLatitude() == null ? "" : " (" + m.getLatitude() + ", " + m.getLongitude() + ")"));
		}
	}

	private void listarTipos() throws SigedanException {
		for (TipoDesastreDTO t : tipoBO.listar()) {
			System.out.println(t.getId() + " - " + t.getNome() + " (" + t.getCategoria().getDescricao() + ")");
		}
	}

	private void listarFontes() throws SigedanException {
		for (FonteDadosDTO f : fonteBO.listar()) {
			System.out.println(f.getId() + " - " + f.getNome() + (f.getUrl() == null ? "" : " - " + f.getUrl()));
		}
	}

	
	}


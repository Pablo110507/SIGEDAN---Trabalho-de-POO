package sigedan.view;

import java.util.List;

import sigedan.bo.FonteDadosBO;
import sigedan.bo.MunicipioBO;
import sigedan.bo.TipoDesastreBO;
import sigedan.dto.FonteDadosDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.dto.TipoDesastreDTO;
import sigedan.util.Entrada;
import sigedan.util.SigedanException;

/**
 * Métodos usados pelos menus para o usuário escolher um município, um tipo de
 * desastre ou uma fonte de dados.
 */
public class Seletor {

	/** Busca por parte do nome e deixa o usuário escolher. Retorna null se não escolher ninguém. */
	public static MunicipioDTO escolherMunicipio() throws SigedanException {
		MunicipioBO bo = new MunicipioBO();
		String texto = Entrada.lerTexto("Parte do nome do município: ");
		List<MunicipioDTO> lista = bo.buscarPorNome(texto);
		if (lista.isEmpty()) {
			System.out.println("Nenhum município encontrado. Cadastre ou importe os municípios antes.");
			return null;
		}
		for (MunicipioDTO m : lista) {
			System.out.println(m.getId() + " - " + m.getNome() + "/" + m.getEstado().getSigla());
		}
		int id = Entrada.lerInt("Código do município: ");
		for (MunicipioDTO m : lista) {
			if (m.getId() == id) {
				return m;
			}
		}
		System.out.println("Código não está na lista.");
		return null;
	}

	public static TipoDesastreDTO escolherTipo() throws SigedanException {
		TipoDesastreBO bo = new TipoDesastreBO();
		List<TipoDesastreDTO> lista = bo.listar();
		if (lista.isEmpty()) {
			System.out.println("Nenhum tipo cadastrado. Use Cadastros > Cadastrar tipos padrão.");
			return null;
		}
		for (TipoDesastreDTO t : lista) {
			System.out.println(t.getId() + " - " + t.getNome() + " (" + t.getCategoria().getDescricao() + ")");
		}
		int id = Entrada.lerInt("Código do tipo: ");
		for (TipoDesastreDTO t : lista) {
			if (t.getId() == id) {
				return t;
			}
		}
		System.out.println("Código não está na lista.");
		return null;
	}

	/** Lista as fontes e permite pular (Enter). Retorna null se o usuário pular. */
	public static FonteDadosDTO escolherFonteOpcional() throws SigedanException {
		FonteDadosBO bo = new FonteDadosBO();
		List<FonteDadosDTO> lista = bo.listar();
		if (lista.isEmpty()) {
			return null;
		}
		for (FonteDadosDTO f : lista) {
			System.out.println(f.getId() + " - " + f.getNome());
		}
		Integer id = Entrada.lerIntOpcional("Código da fonte (Enter para pular): ");
		if (id == null) {
			return null;
		}
		for (FonteDadosDTO f : lista) {
			if (f.getId() == id) {
				return f;
			}
		}
		System.out.println("Código não está na lista; fonte não informada.");
		return null;
	}

}

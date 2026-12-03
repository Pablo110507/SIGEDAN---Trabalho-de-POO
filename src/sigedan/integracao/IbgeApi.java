package sigedan.integracao;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sigedan.dto.EstadoDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.util.SigedanException;

/**
 * API de localidades do IBGE: lista os estados e os municípios do Brasil.
 * esses códigos do IBGE são usados como id de estado e de município.
 */
public class IbgeApi {

	private static final String BASE = "https://servicodados.ibge.gov.br/api/v1/localidades/";

	public List<EstadoDTO> buscarEstados() throws SigedanException {
		return lerEstados(ClienteHttp.get(BASE + "estados?orderBy=nome"));
	}

	/** Lê o JSON devolvido pelo IBGE e monta a lista de estados. */
	List<EstadoDTO> lerEstados(String json) throws SigedanException {
		Pattern padrao = Pattern.compile(
				"\\{\\s*\"id\"\\s*:\\s*(\\d+)\\s*,\\s*\"sigla\"\\s*:\\s*\"([A-Za-z]{2})\"\\s*,"
				+ "\\s*\"nome\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"regiao\"");
		
	//A linha verde é um molde (regex) que procura cada estado dentro do texto que a 
	//API do IBGE devolve. Os parênteses capturam o id, a sigla e o nome
	// d é numero, s é espaço e [A-Za-z][{2} sao duas letras
		
		
		Matcher m = padrao.matcher(json);
		List<EstadoDTO> estados = new ArrayList<EstadoDTO>();
		while (m.find()) {
			EstadoDTO estado = new EstadoDTO();
			estado.setId(Integer.parseInt(m.group(1)));
			estado.setSigla(m.group(2).toUpperCase());
			estado.setNome(JsonSimples.desescapar(m.group(3)));
			estados.add(estado);
		}
		if (estados.isEmpty()) {
			throw new SigedanException("A resposta do IBGE não trouxe estados (formato inesperado).");
		}
		return estados;
	}

	public List<MunicipioDTO> buscarMunicipios(EstadoDTO estado) throws SigedanException {
		return lerMunicipios(ClienteHttp.get(BASE + "estados/" + estado.getSigla() + "/municipios?orderBy=nome"),
				estado);
	}

	/** Lê o JSON devolvido pelo IBGE e monta a lista de municípios do estado. */
	List<MunicipioDTO> lerMunicipios(String json, EstadoDTO estado) throws SigedanException {
		// cada município começa com "id" e "nome"; os outros "id"/"nome" são de objetos internos
		Pattern padrao = Pattern.compile(
				"\\{\\s*\"id\"\\s*:\\s*(\\d+)\\s*,\\s*\"nome\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"microrregiao\"");
		Matcher m = padrao.matcher(json);
		List<MunicipioDTO> municipios = new ArrayList<MunicipioDTO>();
		while (m.find()) {
			MunicipioDTO municipio = new MunicipioDTO();
			municipio.setId(Integer.parseInt(m.group(1)));
			municipio.setNome(JsonSimples.desescapar(m.group(2)));
			municipio.setEstado(estado);
			municipios.add(municipio);
		}
		if (municipios.isEmpty()) {
			throw new SigedanException("A resposta do IBGE não trouxe municípios (formato inesperado).");
		}
		return municipios;
	}

}

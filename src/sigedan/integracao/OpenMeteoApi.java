package sigedan.integracao;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sigedan.dto.DadoClimaticoDTO;
import sigedan.util.SigedanException;

/**
 * API Open-Meteo (versao gratuita, sem chave): busca as coordenadas de um município
 * e a chuva diária histórica naquele ponto.
 */
public class OpenMeteoApi {

	private static final String GEOCODIFICACAO = "https://geocoding-api.open-meteo.com/v1/search";
	private static final String HISTORICO = "https://archive-api.open-meteo.com/v1/archive";

	/**
	 * Procura o município pelo nome e confere o estado.
	 * Retorna {latitude, longitude} ou null se não encontrar.
	 */
	public double[] buscarCoordenadas(String nomeMunicipio, String nomeEstado) throws SigedanException {
		String url = GEOCODIFICACAO + "?name=" + URLEncoder.encode(nomeMunicipio, StandardCharsets.UTF_8)
				+ "&count=20&language=pt&countryCode=BR&format=json";
		return lerCoordenadas(ClienteHttp.get(url), nomeMunicipio, nomeEstado);
	}

	double[] lerCoordenadas(String json, String nomeMunicipio, String nomeEstado) {
		// cada resultado é um objeto simples, sem objetos aninhados
		Matcher objetos = Pattern.compile("\\{[^{}]*\\}").matcher(json);
		while (objetos.find()) {
			String objeto = objetos.group();
			String nome = texto(objeto, "name");
			String estado = texto(objeto, "admin1");
			Double latitude = numero(objeto, "latitude");
			Double longitude = numero(objeto, "longitude");
			if (nome != null && estado != null && latitude != null && longitude != null
					&& semAcento(nome).equals(semAcento(nomeMunicipio))
					&& semAcento(estado).equals(semAcento(nomeEstado))) {
				return new double[] { latitude, longitude };
			}
		}
		return null;
	}

	/**
	 * Chuva diária (mm) entre as duas datas. O município e a fonte são preenchidos
	 * por quem chamar este método.
	 */
	public List<DadoClimaticoDTO> buscarPrecipitacao(double latitude, double longitude, LocalDate inicio,
			LocalDate fim) throws SigedanException {
		String url = HISTORICO + "?latitude=" + latitude + "&longitude=" + longitude
				+ "&start_date=" + inicio + "&end_date=" + fim
				+ "&daily=precipitation_sum&timezone=America%2FSao_Paulo";
		return lerPrecipitacao(ClienteHttp.get(url));
	}

	List<DadoClimaticoDTO> lerPrecipitacao(String json) throws SigedanException {
		List<String> datas = JsonSimples.lerLista(json, "time");
		List<String> chuvas = JsonSimples.lerLista(json, "precipitation_sum");
		if (datas.isEmpty() || datas.size() != chuvas.size()) {
			throw new SigedanException("Resposta da Open-Meteo em formato inesperado.");
		}

		List<DadoClimaticoDTO> dados = new ArrayList<DadoClimaticoDTO>();
		for (int i = 0; i < datas.size(); i++) {
			if (chuvas.get(i).equals("null")) {
				continue; // dia sem medição
			}
			DadoClimaticoDTO d = new DadoClimaticoDTO();
			d.setData(LocalDate.parse(datas.get(i)));
			d.setPrecipitacaoMm(Double.valueOf(chuvas.get(i)));
			dados.add(d);
		}
		return dados;
	}

	// ------------------------------------------------------------------

	private String texto(String objeto, String chave) {
		Matcher m = Pattern.compile("\"" + chave + "\"\\s*:\\s*\"([^\"]*)\"").matcher(objeto);
		return m.find() ? JsonSimples.desescapar(m.group(1)) : null;
	}

	private Double numero(String objeto, String chave) {
		Matcher m = Pattern.compile("\"" + chave + "\"\\s*:\\s*(-?[0-9.]+)").matcher(objeto);
		return m.find() ? Double.valueOf(m.group(1)) : null;
	}

	private String semAcento(String texto) {
		String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFD);
		return normalizado.replaceAll("\\p{M}", "").trim().toLowerCase();
	}

}

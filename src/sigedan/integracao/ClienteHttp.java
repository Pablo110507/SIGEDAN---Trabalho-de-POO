package sigedan.integracao;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import sigedan.util.SigedanException;

/**
 * Faz requisições GET para as APIs externas.
 */
public class ClienteHttp {

	private static final HttpClient cliente = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(20))
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();

	public static String get(String url) throws SigedanException {
		HttpRequest requisicao = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.timeout(Duration.ofSeconds(60))
				.header("Accept", "application/json")
				.header("User-Agent", "SIGEDAN-trabalho-POO")
				.GET()
				.build();
		try {
			HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
			if (resposta.statusCode() != 200) {
				throw new SigedanException("A API respondeu com status " + resposta.statusCode() + " para " + url);
			}
			return resposta.body();
		} catch (IOException e) {
			throw new SigedanException("Falha de conexão com a API (" + e.getMessage() + ").", e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new SigedanException("Requisição interrompida.", e);
		}
	}

}
//o httpclient serve como a ferramenta do java para acessar a internet
//connect timeout, se passar 20 segundos, nao abre mais
//follow redirects, se o site mudar o endereço, ele segue sozinho
//static final é criado uma vez e reaproveitado em todas chamadas

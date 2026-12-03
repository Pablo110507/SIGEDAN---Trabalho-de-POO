package sigedan.integracao;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sigedan.dto.RegistroS2idDTO;
import sigedan.util.SigedanException;

/**
 * Lê o arquivo CSV de registros do S2iD e transforma cada linha em um
 * RegistroS2idDTO. Colunas esperadas no cabeçalho: uf, mun, proto, cobrade,
 * status, dt, mortos.
 */
public class LeitorS2idCsv {

	// o protocolo tem o código IBGE do município: UF-F-3148608-13214-20131231
	private static final Pattern PROTOCOLO = Pattern.compile("^[A-Z]{2}-[A-Z]-(\\d{7})-");

	/** Linhas com data ou código inválidos voltam com data nula ou código 0, para o BO contar. */
	public List<RegistroS2idDTO> ler(File arquivo) throws SigedanException {
		if (arquivo == null || !arquivo.isFile()) {
			throw new SigedanException("Arquivo não encontrado.");
		}
		List<RegistroS2idDTO> lista = new ArrayList<RegistroS2idDTO>();
		try (BufferedReader leitor = Files.newBufferedReader(arquivo.toPath(), StandardCharsets.UTF_8)) {
			String cabecalho = leitor.readLine();
			if (cabecalho == null) {
				throw new SigedanException("O arquivo está vazio.");
			}
			Map<String, Integer> colunas = mapearColunas(cabecalho);
			String linha;
			while ((linha = leitor.readLine()) != null) {
				if (linha.trim().isEmpty()) {
					continue;
				}
				lista.add(lerLinha(linha, colunas));
			}
		} catch (IOException e) {
			throw new SigedanException("Erro ao ler o arquivo: " + e.getMessage(), e);
		}
		return lista;
	}

	private Map<String, Integer> mapearColunas(String cabecalho) throws SigedanException {
		Map<String, Integer> colunas = new HashMap<String, Integer>();
		String[] nomes = cabecalho.replace("﻿", "").split(",");
		for (int i = 0; i < nomes.length; i++) {
			colunas.put(nomes[i].trim().toLowerCase(), i);
		}
		String[] obrigatorias = { "uf", "mun", "proto", "cobrade", "dt", "mortos" };
		for (String nome : obrigatorias) {
			if (!colunas.containsKey(nome)) {
				throw new SigedanException("O arquivo não tem a coluna '" + nome
						+ "'. Use o arquivo s2id_master_2013_2025.csv.");
			}
		}
		return colunas;
	}

	private RegistroS2idDTO lerLinha(String linha, Map<String, Integer> colunas) {
		String[] campos = linha.split(",", -1);
		RegistroS2idDTO r = new RegistroS2idDTO();
		r.setUf(campo(campos, colunas, "uf"));
		r.setMunicipio(campo(campos, colunas, "mun"));
		r.setProtocolo(campo(campos, colunas, "proto"));
		r.setCobrade(campo(campos, colunas, "cobrade"));
		r.setStatus(campo(campos, colunas, "status"));

		Matcher m = PROTOCOLO.matcher(r.getProtocolo());
		if (m.find()) {
			r.setCodigoIbge(Integer.parseInt(m.group(1)));
		}
		try {
			r.setData(LocalDate.parse(campo(campos, colunas, "dt")));
		} catch (DateTimeParseException e) {
			r.setData(null);
		}
		try {
			r.setMortos(Integer.parseInt(campo(campos, colunas, "mortos")));
		} catch (NumberFormatException e) {
			r.setMortos(0);
		}
		return r;
	}

	private String campo(String[] campos, Map<String, Integer> colunas, String nome) {
		Integer posicao = colunas.get(nome);
		if (posicao == null || posicao >= campos.length) {
			return "";
		}
		return campos[posicao].trim();
	}

}

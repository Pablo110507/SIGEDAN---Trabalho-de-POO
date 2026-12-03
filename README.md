# SIGEDAN - Sistema de Gerenciamento e Análise Estatística de Desastres Naturais

Trabalho de Programação Orientada a Objetos (IF Catarinense - Rio do Sul).
Sistema em Java (console) com MySQL, padrão BO/DAO/DTO, focado nas enchentes do Alto Vale do Itajaí.

## Fontes de dados
- API do IBGE: estados e municípios
- API Open-Meteo: coordenadas e chuva diária
- Arquivo CSV do S2iD (Defesa Civil Nacional): ocorrências de desastres de 2013 a 2025

## Como montar o banco
1. No MySQL Workbench, rode:
   CREATE DATABASE sigedan;
   USE sigedan;
2. Abra e execute o arquivo `banco/sigedan_completo.sql` (cria as tabelas e carrega os dados).

## Como rodar
1. Importe o projeto no Eclipse.
2. Em `src/sigedan/util/Conexao.java`, coloque o usuário e a senha do seu MySQL.
3. Rode a classe `Main`.
4. Os gráficos são gerados no arquivo `grafico_sigedan.html` (abra no navegador; precisa de internet).

## Diagramas
Os diagramas de classes e ER estão na pasta `diagramas`.

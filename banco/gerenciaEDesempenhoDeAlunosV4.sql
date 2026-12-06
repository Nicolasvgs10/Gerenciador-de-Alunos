-- =====================================================================
-- Gerenciador de Alunos: banco de dados V4
-- Compatível com o pacote model/ do projeto Java (versão com back-end).
-- MySQL 8.0.16 ou mais novo (por causa dos CHECK).
--
-- Mudanças em relação ao V3:
--   * chave primária simples + AUTO_INCREMENT em todas as tabelas
--   * tabela "teste" removida
--   * Turma.nome, Turma.idProfessor, Disciplina.idProfessor (novos)
--   * Aluno.matricula agora é texto; Aluno ganhou idAluno
--   * Disciplina.fCalcMedia (DOUBLE) virou regraCalculo (ENUM)
--   * Turma_Disciplina sem a coluna de professor
--   * nova tabela Atividade_Turma
--   * nota ligada a CriterioAvaliacao (não mais direto à Atividade) + dataLancamento
--   * CriterioAvaliacao sem QTDCriterios; notaMax com casas decimais
--   * ObservacaoAluno ganhou idProfessor
--   * RelatorioGeral guarda só a data de geração (as médias são calculadas na hora)
-- =====================================================================

SET @OLD_UNIQUE_CHECKS = @@UNIQUE_CHECKS, UNIQUE_CHECKS = 0;
SET @OLD_FOREIGN_KEY_CHECKS = @@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS = 0;

DROP SCHEMA IF EXISTS gerencia_alunos;
CREATE SCHEMA gerencia_alunos DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gerencia_alunos;

-- ---------------------------------------------------------------------
-- user_Professor  (classe UserProfessor: usuario, senha)
-- ---------------------------------------------------------------------
CREATE TABLE user_Professor (
  idProfessor    INT          NOT NULL AUTO_INCREMENT,
  usuario        VARCHAR(50)  NOT NULL,
  senhaProfessor VARCHAR(255) NOT NULL,           -- cabe um hash, se vocês quiserem usar
  PRIMARY KEY (idProfessor),
  UNIQUE KEY uq_professor_usuario (usuario),
  CONSTRAINT ck_professor_senha CHECK (CHAR_LENGTH(senhaProfessor) >= 4)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Turma  (classe Turma: id, nome, anoTurma, turno)
-- UserProfessor 1 <>-- 0..* Turma
-- ---------------------------------------------------------------------
CREATE TABLE Turma (
  idTurma     INT          NOT NULL AUTO_INCREMENT,
  nome        VARCHAR(45)  NOT NULL,
  anoTurma    INT          NOT NULL,
  turno       ENUM('Manhã', 'Tarde', 'Noite') NOT NULL,
  idProfessor INT          NOT NULL,
  PRIMARY KEY (idTurma),
  UNIQUE KEY uq_turma_nome_ano (idProfessor, nome, anoTurma),  -- "nome e ano não podem se repetir"
  CONSTRAINT ck_turma_ano CHECK (anoTurma BETWEEN 2000 AND 2100),
  CONSTRAINT fk_Turma_Professor
    FOREIGN KEY (idProfessor) REFERENCES user_Professor (idProfessor)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Aluno  (classe Aluno: id, nomeAluno, matricula, distorcaoIdade, dataMatricula, turma)
-- Turma 1 <>-- 0..* Aluno
-- Turma com alunos não pode ser excluída -> RESTRICT
-- ---------------------------------------------------------------------
CREATE TABLE Aluno (
  idAluno        INT          NOT NULL AUTO_INCREMENT,
  matricula      VARCHAR(20)  NOT NULL,
  nomeAluno      VARCHAR(200) NOT NULL,
  dataMatricula  DATE         NOT NULL DEFAULT (CURRENT_DATE),
  distorcaoIdade TINYINT(1)   NOT NULL DEFAULT 0,
  idTurma        INT          NOT NULL,
  PRIMARY KEY (idAluno),
  UNIQUE KEY uq_aluno_matricula (matricula),
  KEY idx_aluno_turma (idTurma),
  KEY idx_aluno_nome (nomeAluno),                -- pesquisa por nome na tela de alunos
  CONSTRAINT fk_Aluno_Turma
    FOREIGN KEY (idTurma) REFERENCES Turma (idTurma)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Disciplina  (classe Disciplina: id, nomeDisciplina, cargaHoraria, regraCalculo)
-- UserProfessor 1 <>-- 0..* Disciplina
-- regraCalculo = nomes do enum MetodoCalculo
-- ---------------------------------------------------------------------
CREATE TABLE Disciplina (
  idDisciplina   INT          NOT NULL AUTO_INCREMENT,
  nomeDisciplina VARCHAR(45)  NOT NULL,
  cargaHoraria   INT          NOT NULL,
  regraCalculo   ENUM('MEDIA_SIMPLES', 'MEDIA_PONDERADA') NOT NULL,
  idProfessor    INT          NOT NULL,
  PRIMARY KEY (idDisciplina),
  UNIQUE KEY uq_disciplina_nome (idProfessor, nomeDisciplina),
  CONSTRAINT ck_disciplina_carga CHECK (cargaHoraria BETWEEN 1 AND 2000),
  CONSTRAINT fk_Disciplina_Professor
    FOREIGN KEY (idProfessor) REFERENCES user_Professor (idProfessor)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Turma_Disciplina  (Turma 0..* <>-- 0..* Disciplina)
-- Excluir turma ou disciplina desfaz o vínculo -> CASCADE
-- ---------------------------------------------------------------------
CREATE TABLE Turma_Disciplina (
  idTurma      INT NOT NULL,
  idDisciplina INT NOT NULL,
  PRIMARY KEY (idTurma, idDisciplina),
  KEY idx_td_disciplina (idDisciplina),
  CONSTRAINT fk_TD_Turma
    FOREIGN KEY (idTurma) REFERENCES Turma (idTurma)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_TD_Disciplina
    FOREIGN KEY (idDisciplina) REFERENCES Disciplina (idDisciplina)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Atividade  (classe Atividade: id, titulo, descricaoAtvd, tipoAtvd,
--             dataAplicacao, prazo, valorAtvd, disciplina)
-- Disciplina 1 <>-- 0..* Atividade
-- RN005: disciplina com atividades não pode ser excluída -> RESTRICT
-- tipoAtvd = nomes do enum TipoAtividade
-- ---------------------------------------------------------------------
CREATE TABLE Atividade (
  idAtividade   INT           NOT NULL AUTO_INCREMENT,
  titulo        VARCHAR(100)  NOT NULL,
  descricaoAtvd TEXT          NOT NULL,
  tipoAtvd      ENUM('PROVA', 'SEMINARIO', 'EXERCICIO', 'TRABALHO') NOT NULL,
  dataAplicacao DATE          NOT NULL,
  prazo         DATE          NOT NULL,
  valorAtvd     DECIMAL(5,2)  NOT NULL,
  idDisciplina  INT           NOT NULL,
  PRIMARY KEY (idAtividade),
  KEY idx_atividade_disciplina (idDisciplina),
  KEY idx_atividade_prazo (prazo),               -- "próximos prazos" no Início
  CONSTRAINT ck_atividade_prazo CHECK (prazo >= dataAplicacao),
  CONSTRAINT ck_atividade_valor CHECK (valorAtvd > 0 AND valorAtvd <= 100),
  CONSTRAINT fk_Atividade_Disciplina
    FOREIGN KEY (idDisciplina) REFERENCES Disciplina (idDisciplina)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Atividade_Turma  (Atividade 0..* —— 1..* Turma)   [NOVA]
-- Turma que participa de atividade não pode ser excluída -> RESTRICT
-- ---------------------------------------------------------------------
CREATE TABLE Atividade_Turma (
  idAtividade INT NOT NULL,
  idTurma     INT NOT NULL,
  PRIMARY KEY (idAtividade, idTurma),
  KEY idx_at_turma (idTurma),
  CONSTRAINT fk_AT_Atividade
    FOREIGN KEY (idAtividade) REFERENCES Atividade (idAtividade)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_AT_Turma
    FOREIGN KEY (idTurma) REFERENCES Turma (idTurma)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- CriterioAvaliacao  (classe CriterioAvaliacao: descricaoCA, notaMax, atividade)
-- Atividade 1 <>-- 1..* CriterioAvaliacao (composição) -> CASCADE
-- Toda atividade nasce com um critério "Envio" que vale o valor dela (minimundo V1.3).
-- ---------------------------------------------------------------------
CREATE TABLE CriterioAvaliacao (
  idCriterio  INT           NOT NULL AUTO_INCREMENT,
  descricaoCA VARCHAR(200)  NOT NULL,
  notaMax     DECIMAL(5,2)  NOT NULL,
  idAtividade INT           NOT NULL,
  PRIMARY KEY (idCriterio),
  KEY idx_criterio_atividade (idAtividade),
  CONSTRAINT ck_criterio_notamax CHECK (notaMax > 0),
  CONSTRAINT fk_Criterio_Atividade
    FOREIGN KEY (idAtividade) REFERENCES Atividade (idAtividade)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- nota  (classe Nota: valorNota, dataLancamento, aluno, criterio)
-- Aluno 1 —— 0..* Nota · Nota 0..* —— 1 CriterioAvaliacao
-- Excluir aluno ou atividade apaga as notas -> CASCADE
-- A regra "nota <= notaMax do critério" fica no Java (Nota.setValorNota).
-- ---------------------------------------------------------------------
CREATE TABLE nota (
  idNota         INT           NOT NULL AUTO_INCREMENT,
  valorNota      DECIMAL(5,2)  NOT NULL,
  dataLancamento DATE          NOT NULL DEFAULT (CURRENT_DATE),
  idAluno        INT           NOT NULL,
  idCriterio     INT           NOT NULL,
  PRIMARY KEY (idNota),
  UNIQUE KEY uq_nota_aluno_criterio (idAluno, idCriterio),   -- uma nota por aluno por critério
  KEY idx_nota_criterio (idCriterio),
  CONSTRAINT ck_nota_valor CHECK (valorNota >= 0),
  CONSTRAINT fk_Nota_Aluno
    FOREIGN KEY (idAluno) REFERENCES Aluno (idAluno)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_Nota_Criterio
    FOREIGN KEY (idCriterio) REFERENCES CriterioAvaliacao (idCriterio)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- ObservacaoAluno  (classe Observacao: dataObs, descricaoObs, aluno, professor)
-- Aluno 1 <>-- 0..* Observacao (composição) -> CASCADE
-- UserProfessor 1 --> 0..* Observacao
-- ---------------------------------------------------------------------
CREATE TABLE ObservacaoAluno (
  idObs        INT   NOT NULL AUTO_INCREMENT,
  descricaoObs TEXT  NOT NULL,
  dataObs      DATE  NOT NULL DEFAULT (CURRENT_DATE),
  idAluno      INT   NOT NULL,
  idProfessor  INT   NOT NULL,
  PRIMARY KEY (idObs),
  KEY idx_obs_aluno (idAluno),
  KEY idx_obs_professor (idProfessor),
  CONSTRAINT ck_obs_tamanho CHECK (CHAR_LENGTH(TRIM(descricaoObs)) >= 5),
  CONSTRAINT fk_Obs_Aluno
    FOREIGN KEY (idAluno) REFERENCES Aluno (idAluno)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_Obs_Professor
    FOREIGN KEY (idProfessor) REFERENCES user_Professor (idProfessor)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- RelatorioGeral  (classe RelatorioGeral: dataGeracao)
-- UserProfessor 1 <>-- 1..* RelatorioGeral
-- Médias e situação NÃO são guardadas: o Java calcula a partir das notas.
-- ---------------------------------------------------------------------
CREATE TABLE RelatorioGeral (
  idRelatorioGeral INT  NOT NULL AUTO_INCREMENT,
  dataGeracao      DATE NOT NULL DEFAULT (CURRENT_DATE),
  idProfessor      INT  NOT NULL,
  PRIMARY KEY (idRelatorioGeral),
  KEY idx_relatorio_professor (idProfessor),
  CONSTRAINT fk_Relatorio_Professor
    FOREIGN KEY (idProfessor) REFERENCES user_Professor (idProfessor)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

SET FOREIGN_KEY_CHECKS = @OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS = @OLD_UNIQUE_CHECKS;

-- ---------------------------------------------------------------------
-- (Opcional) professor de teste, o mesmo do DadosExemplo.java
-- ---------------------------------------------------------------------
-- INSERT INTO user_Professor (usuario, senhaProfessor) VALUES ('jorge', '1234');
-- INSERT INTO RelatorioGeral (idProfessor) VALUES (LAST_INSERT_ID());

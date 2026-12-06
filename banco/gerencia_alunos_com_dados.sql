-- MySQL dump 10.13  Distrib 26.10.0, for Win64 (x86_64)
--
-- Host: localhost    Database: gerencia_alunos
-- ------------------------------------------------------
-- Server version	26.10.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `gerencia_alunos`
--

/*!40000 DROP DATABASE IF EXISTS `gerencia_alunos`*/;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `gerencia_alunos` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `gerencia_alunos`;

--
-- Table structure for table `Aluno`
--

DROP TABLE IF EXISTS `Aluno`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Aluno` (
  `idAluno` int NOT NULL AUTO_INCREMENT,
  `matricula` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nomeAluno` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `dataMatricula` date NOT NULL DEFAULT (curdate()),
  `distorcaoIdade` tinyint(1) NOT NULL DEFAULT '0',
  `idTurma` int NOT NULL,
  PRIMARY KEY (`idAluno`),
  UNIQUE KEY `uq_aluno_matricula` (`matricula`),
  KEY `idx_aluno_turma` (`idTurma`),
  KEY `idx_aluno_nome` (`nomeAluno`),
  CONSTRAINT `fk_Aluno_Turma` FOREIGN KEY (`idTurma`) REFERENCES `Turma` (`idTurma`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Aluno`
--

LOCK TABLES `Aluno` WRITE;
/*!40000 ALTER TABLE `Aluno` DISABLE KEYS */;
INSERT INTO `Aluno` VALUES (1,'2026001','Ana Beatriz Souza','2026-11-28',0,1),(2,'2026002','Bruno Lima','2026-11-28',0,1),(3,'2026003','Carla Dias','2026-11-28',0,1),(4,'2026004','Davi Tukano','2026-11-28',1,1),(5,'2026005','Eduarda Ramos','2026-11-28',0,1),(6,'2026006','Felipe Moraes','2026-11-28',0,2),(7,'2026007','Gabriela Kambeba','2026-11-28',0,2),(8,'2026008','Heitor Nunes','2026-11-28',0,2),(9,'2026009','João Pedro Silva','2026-11-28',0,3),(10,'2026010','Kauã Baniwa','2026-11-28',0,3),(11,'2026011','Larissa Melo','2026-11-28',0,3),(12,'2026012','Marcos Vinícius','2026-11-28',1,3);
/*!40000 ALTER TABLE `Aluno` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Atividade`
--

DROP TABLE IF EXISTS `Atividade`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Atividade` (
  `idAtividade` int NOT NULL AUTO_INCREMENT,
  `titulo` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descricaoAtvd` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipoAtvd` enum('PROVA','SEMINARIO','EXERCICIO','TRABALHO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `dataAplicacao` date NOT NULL,
  `prazo` date NOT NULL,
  `valorAtvd` decimal(5,2) NOT NULL,
  `idDisciplina` int NOT NULL,
  PRIMARY KEY (`idAtividade`),
  KEY `idx_atividade_disciplina` (`idDisciplina`),
  KEY `idx_atividade_prazo` (`prazo`),
  CONSTRAINT `fk_Atividade_Disciplina` FOREIGN KEY (`idDisciplina`) REFERENCES `Disciplina` (`idDisciplina`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `ck_atividade_prazo` CHECK ((`prazo` >= `dataAplicacao`)),
  CONSTRAINT `ck_atividade_valor` CHECK (((`valorAtvd` > 0) and (`valorAtvd` <= 100)))
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Atividade`
--

LOCK TABLES `Atividade` WRITE;
/*!40000 ALTER TABLE `Atividade` DISABLE KEYS */;
INSERT INTO `Atividade` VALUES (1,'Prova 1 - Frações','Operações com frações e números mistos.','PROVA','2026-10-29','2026-10-29',10.00,3),(2,'Lista de exercícios 1','Exercícios 1 a 20 da página 45.','EXERCICIO','2026-11-14','2026-11-21',2.00,3),(3,'Trabalho em grupo','Pesquisa sobre a matemática no cotidiano da aldeia.','TRABALHO','2026-11-25','2026-12-02',5.00,3),(4,'Trabalho escrito - Minha comunidade','Texto dissertativo de 20 a 30 linhas.','TRABALHO','2026-11-08','2026-11-15',10.00,2),(5,'Seminário - Contos indígenas','Apresentação em grupos de 4 alunos.','SEMINARIO','2026-11-29','2026-11-29',10.00,2),(6,'Prova - Ecossistemas','Cadeia alimentar e biomas brasileiros.','PROVA','2026-11-18','2026-11-18',10.00,1);
/*!40000 ALTER TABLE `Atividade` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Atividade_Turma`
--

DROP TABLE IF EXISTS `Atividade_Turma`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Atividade_Turma` (
  `idAtividade` int NOT NULL,
  `idTurma` int NOT NULL,
  PRIMARY KEY (`idAtividade`,`idTurma`),
  KEY `idx_at_turma` (`idTurma`),
  CONSTRAINT `fk_AT_Atividade` FOREIGN KEY (`idAtividade`) REFERENCES `Atividade` (`idAtividade`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_AT_Turma` FOREIGN KEY (`idTurma`) REFERENCES `Turma` (`idTurma`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Atividade_Turma`
--

LOCK TABLES `Atividade_Turma` WRITE;
/*!40000 ALTER TABLE `Atividade_Turma` DISABLE KEYS */;
INSERT INTO `Atividade_Turma` VALUES (1,1),(2,1),(3,1),(4,1),(5,1),(1,2),(2,2),(3,2),(4,2),(5,2),(1,3),(2,3),(6,3);
/*!40000 ALTER TABLE `Atividade_Turma` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `CriterioAvaliacao`
--

DROP TABLE IF EXISTS `CriterioAvaliacao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `CriterioAvaliacao` (
  `idCriterio` int NOT NULL AUTO_INCREMENT,
  `descricaoCA` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `notaMax` decimal(5,2) NOT NULL,
  `idAtividade` int NOT NULL,
  PRIMARY KEY (`idCriterio`),
  KEY `idx_criterio_atividade` (`idAtividade`),
  CONSTRAINT `fk_Criterio_Atividade` FOREIGN KEY (`idAtividade`) REFERENCES `Atividade` (`idAtividade`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_criterio_notamax` CHECK ((`notaMax` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `CriterioAvaliacao`
--

LOCK TABLES `CriterioAvaliacao` WRITE;
/*!40000 ALTER TABLE `CriterioAvaliacao` DISABLE KEYS */;
INSERT INTO `CriterioAvaliacao` VALUES (1,'Nota',10.00,1),(2,'Nota',2.00,2),(3,'Nota',5.00,3),(4,'Nota',10.00,4),(5,'Nota',10.00,5),(6,'Nota',10.00,6);
/*!40000 ALTER TABLE `CriterioAvaliacao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Disciplina`
--

DROP TABLE IF EXISTS `Disciplina`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Disciplina` (
  `idDisciplina` int NOT NULL AUTO_INCREMENT,
  `nomeDisciplina` varchar(45) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cargaHoraria` int NOT NULL,
  `regraCalculo` enum('MEDIA_SIMPLES','MEDIA_PONDERADA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `idProfessor` int NOT NULL,
  PRIMARY KEY (`idDisciplina`),
  UNIQUE KEY `uq_disciplina_nome` (`idProfessor`,`nomeDisciplina`),
  CONSTRAINT `fk_Disciplina_Professor` FOREIGN KEY (`idProfessor`) REFERENCES `user_Professor` (`idProfessor`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_disciplina_carga` CHECK ((`cargaHoraria` between 1 and 2000))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Disciplina`
--

LOCK TABLES `Disciplina` WRITE;
/*!40000 ALTER TABLE `Disciplina` DISABLE KEYS */;
INSERT INTO `Disciplina` VALUES (1,'Ciências',40,'MEDIA_SIMPLES',1),(2,'Língua Portuguesa',80,'MEDIA_SIMPLES',1),(3,'Matemática',80,'MEDIA_PONDERADA',1),(4,'Artes',40,'MEDIA_SIMPLES',1);
/*!40000 ALTER TABLE `Disciplina` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nota`
--

DROP TABLE IF EXISTS `nota`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nota` (
  `idNota` int NOT NULL AUTO_INCREMENT,
  `valorNota` decimal(5,2) NOT NULL,
  `dataLancamento` date NOT NULL DEFAULT (curdate()),
  `idAluno` int NOT NULL,
  `idCriterio` int NOT NULL,
  PRIMARY KEY (`idNota`),
  UNIQUE KEY `uq_nota_aluno_criterio` (`idAluno`,`idCriterio`),
  KEY `idx_nota_criterio` (`idCriterio`),
  CONSTRAINT `fk_Nota_Aluno` FOREIGN KEY (`idAluno`) REFERENCES `Aluno` (`idAluno`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_Nota_Criterio` FOREIGN KEY (`idCriterio`) REFERENCES `CriterioAvaliacao` (`idCriterio`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_nota_valor` CHECK ((`valorNota` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nota`
--

LOCK TABLES `nota` WRITE;
/*!40000 ALTER TABLE `nota` DISABLE KEYS */;
INSERT INTO `nota` VALUES (1,8.50,'2026-11-28',1,1),(2,6.00,'2026-11-28',2,1),(3,9.50,'2026-11-28',3,1),(4,4.50,'2026-11-28',4,1),(5,7.00,'2026-11-28',5,1),(6,7.50,'2026-11-28',6,1),(7,9.00,'2026-11-28',7,1),(8,5.50,'2026-11-28',8,1),(9,8.00,'2026-11-28',9,1),(10,6.50,'2026-11-28',10,1),(11,9.50,'2026-11-28',11,1),(12,7.00,'2026-11-28',12,1),(13,2.00,'2026-11-28',1,2),(14,1.50,'2026-11-28',2,2),(15,2.00,'2026-11-28',3,2),(16,1.00,'2026-11-28',4,2),(17,1.50,'2026-11-28',5,2),(18,2.00,'2026-11-28',6,2),(19,2.00,'2026-11-28',7,2),(20,1.00,'2026-11-28',8,2),(21,1.50,'2026-11-28',9,2),(22,1.50,'2026-11-28',10,2),(23,2.00,'2026-11-28',11,2),(24,2.00,'2026-11-28',12,2),(25,9.00,'2026-11-28',1,4),(26,7.00,'2026-11-28',2,4),(27,8.00,'2026-11-28',3,4),(28,6.00,'2026-11-28',4,4),(29,8.50,'2026-11-28',5,4),(30,7.50,'2026-11-28',6,4),(31,9.50,'2026-11-28',7,4),(32,6.50,'2026-11-28',8,4),(33,7.00,'2026-11-28',9,6),(34,8.50,'2026-11-28',10,6),(35,6.00,'2026-11-28',11,6),(36,5.00,'2026-11-28',12,6);
/*!40000 ALTER TABLE `nota` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ObservacaoAluno`
--

DROP TABLE IF EXISTS `ObservacaoAluno`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ObservacaoAluno` (
  `idObs` int NOT NULL AUTO_INCREMENT,
  `descricaoObs` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `dataObs` date NOT NULL DEFAULT (curdate()),
  `idAluno` int NOT NULL,
  `idProfessor` int NOT NULL,
  PRIMARY KEY (`idObs`),
  KEY `idx_obs_aluno` (`idAluno`),
  KEY `idx_obs_professor` (`idProfessor`),
  CONSTRAINT `fk_Obs_Aluno` FOREIGN KEY (`idAluno`) REFERENCES `Aluno` (`idAluno`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_Obs_Professor` FOREIGN KEY (`idProfessor`) REFERENCES `user_Professor` (`idProfessor`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_obs_tamanho` CHECK ((char_length(trim(`descricaoObs`)) >= 5))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ObservacaoAluno`
--

LOCK TABLES `ObservacaoAluno` WRITE;
/*!40000 ALTER TABLE `ObservacaoAluno` DISABLE KEYS */;
INSERT INTO `ObservacaoAluno` VALUES (1,'Muito participativa nas aulas práticas.','2026-11-28',3,1),(2,'Dificuldade com frações; combinar reforço no contraturno.','2026-11-28',4,1),(3,'Melhorou bastante na leitura em voz alta.','2026-11-28',7,1);
/*!40000 ALTER TABLE `ObservacaoAluno` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `RelatorioGeral`
--

DROP TABLE IF EXISTS `RelatorioGeral`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `RelatorioGeral` (
  `idRelatorioGeral` int NOT NULL AUTO_INCREMENT,
  `dataGeracao` date NOT NULL DEFAULT (curdate()),
  `idProfessor` int NOT NULL,
  PRIMARY KEY (`idRelatorioGeral`),
  KEY `idx_relatorio_professor` (`idProfessor`),
  CONSTRAINT `fk_Relatorio_Professor` FOREIGN KEY (`idProfessor`) REFERENCES `user_Professor` (`idProfessor`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `RelatorioGeral`
--

LOCK TABLES `RelatorioGeral` WRITE;
/*!40000 ALTER TABLE `RelatorioGeral` DISABLE KEYS */;
INSERT INTO `RelatorioGeral` VALUES (1,'2026-11-28',1);
/*!40000 ALTER TABLE `RelatorioGeral` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Turma`
--

DROP TABLE IF EXISTS `Turma`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Turma` (
  `idTurma` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(45) COLLATE utf8mb4_unicode_ci NOT NULL,
  `anoTurma` int NOT NULL,
  `turno` enum('Manhã','Tarde','Noite') COLLATE utf8mb4_unicode_ci NOT NULL,
  `idProfessor` int NOT NULL,
  PRIMARY KEY (`idTurma`),
  UNIQUE KEY `uq_turma_nome_ano` (`idProfessor`,`nome`,`anoTurma`),
  CONSTRAINT `fk_Turma_Professor` FOREIGN KEY (`idProfessor`) REFERENCES `user_Professor` (`idProfessor`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `ck_turma_ano` CHECK ((`anoTurma` between 2000 and 2100))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Turma`
--

LOCK TABLES `Turma` WRITE;
/*!40000 ALTER TABLE `Turma` DISABLE KEYS */;
INSERT INTO `Turma` VALUES (1,'1º Ano A',2026,'Manhã',1),(2,'1º Ano B',2026,'Tarde',1),(3,'2º Ano A',2026,'Manhã',1),(4,'2 ano B',2026,'Manhã',1);
/*!40000 ALTER TABLE `Turma` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `Turma_Disciplina`
--

DROP TABLE IF EXISTS `Turma_Disciplina`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `Turma_Disciplina` (
  `idTurma` int NOT NULL,
  `idDisciplina` int NOT NULL,
  PRIMARY KEY (`idTurma`,`idDisciplina`),
  KEY `idx_td_disciplina` (`idDisciplina`),
  CONSTRAINT `fk_TD_Disciplina` FOREIGN KEY (`idDisciplina`) REFERENCES `Disciplina` (`idDisciplina`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_TD_Turma` FOREIGN KEY (`idTurma`) REFERENCES `Turma` (`idTurma`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `Turma_Disciplina`
--

LOCK TABLES `Turma_Disciplina` WRITE;
/*!40000 ALTER TABLE `Turma_Disciplina` DISABLE KEYS */;
INSERT INTO `Turma_Disciplina` VALUES (3,1),(1,2),(2,2),(1,3),(2,3),(3,3);
/*!40000 ALTER TABLE `Turma_Disciplina` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_Professor`
--

DROP TABLE IF EXISTS `user_Professor`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_Professor` (
  `idProfessor` int NOT NULL AUTO_INCREMENT,
  `usuario` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `senhaProfessor` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`idProfessor`),
  UNIQUE KEY `uq_professor_usuario` (`usuario`),
  CONSTRAINT `ck_professor_senha` CHECK ((char_length(`senhaProfessor`) >= 4))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_Professor`
--

LOCK TABLES `user_Professor` WRITE;
/*!40000 ALTER TABLE `user_Professor` DISABLE KEYS */;
INSERT INTO `user_Professor` VALUES (1,'jorge','1234');
/*!40000 ALTER TABLE `user_Professor` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed

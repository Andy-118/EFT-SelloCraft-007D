-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 08-12-2026 a las 05:53:06
-- Versión del servidor: 10.11.16-MariaDB
-- Versión de PHP: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `sellos_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `comprador`
--

CREATE TABLE `comprador` (
  `codigo` varchar(8) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `correo` varchar(120) NOT NULL
) ;

--
-- Volcado de datos para la tabla `comprador`
--

INSERT INTO `comprador` (`codigo`, `nombre`, `correo`) VALUES
('ENT-0001', 'Imprenta Los Andes', 'contacto@losandes.test'),
('ENT-0002', 'Papelería Valle Verde', 'ventas@valleverde.test'),
('ENT-0003', 'Notaría Costa Azul', 'oficina@costaazul.test');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `orden_sello`
--

CREATE TABLE `orden_sello` (
  `codigo` varchar(8) NOT NULL,
  `descripcion` varchar(255) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `estado` enum('PENDIENTE','EN_PROCESO','FINALIZADA') NOT NULL DEFAULT 'PENDIENTE',
  `tipo` enum('MANUAL','AUTOMATICO') NOT NULL,
  `comprador_codigo` varchar(8) NOT NULL
) ;

--
-- Volcado de datos para la tabla `orden_sello`
--

INSERT INTO `orden_sello` (`codigo`, `descripcion`, `cantidad`, `estado`, `tipo`, `comprador_codigo`) VALUES
('SEL-0001', 'Sello de recepción para oficina', 2, 'PENDIENTE', 'MANUAL', 'ENT-0001'),
('SEL-0002', 'Sello de facturas con fecha', 3, 'EN_PROCESO', 'AUTOMATICO', 'ENT-0002'),
('SEL-0003', 'Sello de firma institucional', 1, 'FINALIZADA', 'MANUAL', 'ENT-0003'),
('SEL-0004', 'Sello de despacho express', 4, 'PENDIENTE', 'AUTOMATICO', 'ENT-0001');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `sello_automatico`
--

CREATE TABLE `sello_automatico` (
  `codigo` varchar(8) NOT NULL,
  `tamano` enum('PEQUENO','GRANDE') NOT NULL,
  `tinta` enum('NEGRA','COLOR') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `sello_automatico`
--

INSERT INTO `sello_automatico` (`codigo`, `tamano`, `tinta`) VALUES
('SEL-0002', 'GRANDE', 'COLOR'),
('SEL-0004', 'PEQUENO', 'NEGRA');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `sello_manual`
--

CREATE TABLE `sello_manual` (
  `codigo` varchar(8) NOT NULL,
  `caracteres` int(11) NOT NULL,
  `material` enum('GOMA','POLIMERO') NOT NULL
) ;

--
-- Volcado de datos para la tabla `sello_manual`
--

INSERT INTO `sello_manual` (`codigo`, `caracteres`, `material`) VALUES
('SEL-0001', 10, 'POLIMERO'),
('SEL-0003', 25, 'GOMA');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `comprador`
--
ALTER TABLE `comprador`
  ADD PRIMARY KEY (`codigo`);

--
-- Indices de la tabla `orden_sello`
--
ALTER TABLE `orden_sello`
  ADD PRIMARY KEY (`codigo`),
  ADD KEY `fk_orden_comprador` (`comprador_codigo`);

--
-- Indices de la tabla `sello_automatico`
--
ALTER TABLE `sello_automatico`
  ADD PRIMARY KEY (`codigo`);

--
-- Indices de la tabla `sello_manual`
--
ALTER TABLE `sello_manual`
  ADD PRIMARY KEY (`codigo`);

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `orden_sello`
--
ALTER TABLE `orden_sello`
  ADD CONSTRAINT `fk_orden_comprador` FOREIGN KEY (`comprador_codigo`) REFERENCES `comprador` (`codigo`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `sello_automatico`
--
ALTER TABLE `sello_automatico`
  ADD CONSTRAINT `fk_automatico_orden` FOREIGN KEY (`codigo`) REFERENCES `orden_sello` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `sello_manual`
--
ALTER TABLE `sello_manual`
  ADD CONSTRAINT `fk_manual_orden` FOREIGN KEY (`codigo`) REFERENCES `orden_sello` (`codigo`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

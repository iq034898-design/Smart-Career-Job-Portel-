-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 09, 2026 at 03:07 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `smartcarrier_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `seeker_resume`
--

CREATE TABLE `seeker_resume` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `full_name` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `summary` text DEFAULT NULL,
  `education` text DEFAULT NULL,
  `experience` text DEFAULT NULL,
  `skills` text DEFAULT NULL,
  `resume_file_path` varchar(255) DEFAULT NULL,
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `seeker_resume`
--

INSERT INTO `seeker_resume` (`id`, `user_id`, `full_name`, `email`, `phone`, `summary`, `education`, `experience`, `skills`, `resume_file_path`, `updated_at`) VALUES
(1, 9, 'Arham ', 'arham123@gmail.com', '03176274861', NULL, NULL, NULL, NULL, '9_1793548661983_testcv.pdf', '2026-11-01 15:57:41'),
(6, 16, 'Arham ', 'mateen888@gmail.com', '03176274861', 'react java pythone', 'BSSE', '4 YEAR', 'java python', '16_1793549339914_Smart_Career_Job_Portal_Project_Final_Proposal-1.docx', '2026-11-01 16:09:56');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `seeker_resume`
--
ALTER TABLE `seeker_resume`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `user_id` (`user_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `seeker_resume`
--
ALTER TABLE `seeker_resume`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

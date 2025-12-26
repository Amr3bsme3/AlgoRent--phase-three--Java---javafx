USE [master]
GO
/****** Object:  Database [AlgoRent_oop]    Script Date: 5/20/2025 12:12:42 PM ******/
CREATE DATABASE [AlgoRent_oop]
 CONTAINMENT = NONE
 ON  PRIMARY 
( NAME = N'AlgoRent_oop', FILENAME = N'C:\Program Files\Microsoft SQL Server\MSSQL16.SQLEXPRESS\MSSQL\DATA\AlgoRent_oop.mdf' , SIZE = 8192KB , MAXSIZE = UNLIMITED, FILEGROWTH = 65536KB )
 LOG ON 
( NAME = N'AlgoRent_oop_log', FILENAME = N'C:\Program Files\Microsoft SQL Server\MSSQL16.SQLEXPRESS\MSSQL\DATA\AlgoRent_oop_log.ldf' , SIZE = 8192KB , MAXSIZE = 2048GB , FILEGROWTH = 65536KB )
 WITH CATALOG_COLLATION = DATABASE_DEFAULT, LEDGER = OFF
GO
ALTER DATABASE [AlgoRent_oop] SET COMPATIBILITY_LEVEL = 160
GO
IF (1 = FULLTEXTSERVICEPROPERTY('IsFullTextInstalled'))
begin
EXEC [AlgoRent_oop].[dbo].[sp_fulltext_database] @action = 'enable'
end
GO
ALTER DATABASE [AlgoRent_oop] SET ANSI_NULL_DEFAULT OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET ANSI_NULLS OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET ANSI_PADDING OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET ANSI_WARNINGS OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET ARITHABORT OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET AUTO_CLOSE ON 
GO
ALTER DATABASE [AlgoRent_oop] SET AUTO_SHRINK OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET AUTO_UPDATE_STATISTICS ON 
GO
ALTER DATABASE [AlgoRent_oop] SET CURSOR_CLOSE_ON_COMMIT OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET CURSOR_DEFAULT  GLOBAL 
GO
ALTER DATABASE [AlgoRent_oop] SET CONCAT_NULL_YIELDS_NULL OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET NUMERIC_ROUNDABORT OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET QUOTED_IDENTIFIER OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET RECURSIVE_TRIGGERS OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET  ENABLE_BROKER 
GO
ALTER DATABASE [AlgoRent_oop] SET AUTO_UPDATE_STATISTICS_ASYNC OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET DATE_CORRELATION_OPTIMIZATION OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET TRUSTWORTHY OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET ALLOW_SNAPSHOT_ISOLATION OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET PARAMETERIZATION SIMPLE 
GO
ALTER DATABASE [AlgoRent_oop] SET READ_COMMITTED_SNAPSHOT OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET HONOR_BROKER_PRIORITY OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET RECOVERY SIMPLE 
GO
ALTER DATABASE [AlgoRent_oop] SET  MULTI_USER 
GO
ALTER DATABASE [AlgoRent_oop] SET PAGE_VERIFY CHECKSUM  
GO
ALTER DATABASE [AlgoRent_oop] SET DB_CHAINING OFF 
GO
ALTER DATABASE [AlgoRent_oop] SET FILESTREAM( NON_TRANSACTED_ACCESS = OFF ) 
GO
ALTER DATABASE [AlgoRent_oop] SET TARGET_RECOVERY_TIME = 60 SECONDS 
GO
ALTER DATABASE [AlgoRent_oop] SET DELAYED_DURABILITY = DISABLED 
GO
ALTER DATABASE [AlgoRent_oop] SET ACCELERATED_DATABASE_RECOVERY = OFF  
GO
ALTER DATABASE [AlgoRent_oop] SET QUERY_STORE = ON
GO
ALTER DATABASE [AlgoRent_oop] SET QUERY_STORE (OPERATION_MODE = READ_WRITE, CLEANUP_POLICY = (STALE_QUERY_THRESHOLD_DAYS = 30), DATA_FLUSH_INTERVAL_SECONDS = 900, INTERVAL_LENGTH_MINUTES = 60, MAX_STORAGE_SIZE_MB = 1000, QUERY_CAPTURE_MODE = AUTO, SIZE_BASED_CLEANUP_MODE = AUTO, MAX_PLANS_PER_QUERY = 200, WAIT_STATS_CAPTURE_MODE = ON)
GO
USE [AlgoRent_oop]
GO
/****** Object:  Table [dbo].[Accepted_Requests]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Accepted_Requests](
	[Accepted_RequestsId] [int] IDENTITY(1,1) NOT NULL,
	[RequestsId] [int] NULL,
	[user_id] [int] NULL,
	[portNum] [varchar](50) NULL,
PRIMARY KEY CLUSTERED 
(
	[Accepted_RequestsId] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Admin]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Admin](
	[admin_id] [int] IDENTITY(1,1) NOT NULL,
	[name] [varchar](100) NOT NULL,
	[email] [varchar](100) NOT NULL,
	[password_hash] [varchar](255) NOT NULL,
	[created_at] [datetime] NULL,
	[updated_at] [datetime] NULL,
PRIMARY KEY CLUSTERED 
(
	[admin_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
UNIQUE NONCLUSTERED 
(
	[email] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Apartment]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Apartment](
	[apartment_id] [int] IDENTITY(1,1) NOT NULL,
	[description] [nvarchar](255) NOT NULL,
	[location] [nvarchar](255) NOT NULL,
	[capacity] [int] NOT NULL,
	[price] [float] NOT NULL,
	[ap_gov_id] [int] NULL,
	[gov] [varchar](100) NULL,
	[makan] [varchar](255) NULL,
	[gender] [varchar](10) NULL,
	[time_of_availability] [varchar](225) NULL,
	[date_of_insert] [date] NULL,
	[availability] [bit] NULL,
	[users_id] [int] NULL,
	[show] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[apartment_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Booked_Appart]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Booked_Appart](
	[booked_appartId] [int] IDENTITY(1,1) NOT NULL,
	[apartment_id] [int] NULL,
	[user_id] [int] NULL,
	[NumOfbookedSlots] [int] NULL,
	[price] [float] NULL,
PRIMARY KEY CLUSTERED 
(
	[booked_appartId] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Chat]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Chat](
	[chat_id] [int] IDENTITY(1,1) NOT NULL,
	[sender_id] [int] NOT NULL,
	[receiver_id] [int] NOT NULL,
	[message] [text] NOT NULL,
	[sent_at] [datetime] NULL,
	[is_read] [bit] NULL,
PRIMARY KEY CLUSTERED 
(
	[chat_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Complins]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Complins](
	[complinsID] [int] IDENTITY(1,1) NOT NULL,
	[Priority] [int] NULL,
	[ProblemType] [varchar](100) NULL,
	[Description] [varchar](500) NULL,
	[users_id] [int] NULL,
	[created_at] [datetime] NULL,
	[status] [nvarchar](20) NULL,
PRIMARY KEY CLUSTERED 
(
	[complinsID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Fav_Apartment]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Fav_Apartment](
	[fav_apartmentId] [int] IDENTITY(1,1) NOT NULL,
	[apartment_id] [int] NULL,
	[user_id] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[fav_apartmentId] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[GiftCard]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[GiftCard](
	[GiftCardId] [int] IDENTITY(1,1) NOT NULL,
	[balance] [int] NULL,
	[start_date] [date] NULL,
	[end_date] [date] NULL,
	[users_id] [int] NULL,
	[shopID] [int] NULL,
	[is_used] [bit] DEFAULT 0,
PRIMARY KEY CLUSTERED 
(
	[GiftCardId] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Notifications]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Notifications](
	[notification_id] [int] IDENTITY(1,1) NOT NULL,
	[priority] [int] NULL,
	[admin_id] [int] NOT NULL,
	[message] [text] NOT NULL,
	[userType] [varchar](255) NULL,
	[created_at] [datetime] NULL,
PRIMARY KEY CLUSTERED 
(
	[notification_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Notifications_Apartment]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Notifications_Apartment](
	[notification_id] [int] IDENTITY(1,1) NOT NULL,
	[priority] [int] NULL,
	[admin_id] [int] NOT NULL,
	[booked_appartId] [int] NOT NULL,
	[message] [text] NOT NULL,
	[created_at] [datetime] NULL,
PRIMARY KEY CLUSTERED 
(
	[notification_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Notifications_Users]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Notifications_Users](
	[notification_id] [int] IDENTITY(1,1) NOT NULL,
	[priority] [int] NULL,
	[admin_id] [int] NOT NULL,
	[user_id] [int] NOT NULL,
	[message] [text] NOT NULL,
	[created_at] [datetime] NULL,
PRIMARY KEY CLUSTERED 
(
	[notification_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Offer]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Offer](
	[offerID] [int] IDENTITY(1,1) NOT NULL,
	[Discount_percentage] [float] NULL,
	[start_date] [date] NULL,
	[end_date] [date] NULL,
	[shopID] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[offerID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Rate]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Rate](
	[rate_id] [int] IDENTITY(1,1) NOT NULL,
	[rate] [float] NULL,
	[sum_of_customers] [int] NULL,
	[apartment_id] [int] NULL,
	[comment] [varchar](500) NULL,
	[users_id] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[rate_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Recommendations]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Recommendations](
	[recommendation_id] [int] IDENTITY(1,1) NOT NULL,
	[user_id] [int] NOT NULL,
	[shopID] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[recommendation_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Requests]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Requests](
	[RequestsId] [int] IDENTITY(1,1) NOT NULL,
	[sender_id] [int] NOT NULL,
	[receiver_id] [int] NOT NULL,
	[RequestsType] [varchar](255) NULL,
	[priority] [int] NULL,
	[RequestsStatis] [varchar](10) NULL,
	[message] [text] NOT NULL,
	[sent_at] [datetime] NULL,
PRIMARY KEY CLUSTERED 
(
	[RequestsId] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Shop]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Shop](
	[shopID] [int] IDENTITY(1,1) NOT NULL,
	[shopName] [varchar](100) NULL,
	[ap_gov_id] [int] NULL,
	[gov] [varchar](100) NULL,
	[makan] [varchar](255) NULL,
	[users_id] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[shopID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[Users]    Script Date: 5/20/2025 12:12:43 PM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[Users](
	[user_id] [int] IDENTITY(1,1) NOT NULL,
	[name] [varchar](100) NOT NULL,
	[email] [varchar](100) NOT NULL,
	[password_hash] [varchar](255) NOT NULL,
	[created_at] [datetime] NULL,
	[usertype] [varchar](50) NULL,
	[Fixertype] [varchar](50) NULL,
	[ap_gov_id] [int] NULL,
	[gov] [varchar](100) NULL,
	[makan] [varchar](255) NULL,
	[done] [bit] NULL,
	[canRate] [bit] NULL,
	[fixer_id] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[user_id] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
UNIQUE NONCLUSTERED 
(
	[email] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
ALTER TABLE [dbo].[Admin] ADD  DEFAULT (getdate()) FOR [created_at]
GO
ALTER TABLE [dbo].[Admin] ADD  DEFAULT (getdate()) FOR [updated_at]
GO
ALTER TABLE [dbo].[Apartment] ADD  DEFAULT ((1)) FOR [availability]
GO
ALTER TABLE [dbo].[Apartment] ADD  CONSTRAINT [DF_Apartment_Show]  DEFAULT ((1)) FOR [show]
GO
ALTER TABLE [dbo].[Chat] ADD  DEFAULT (getdate()) FOR [sent_at]
GO
ALTER TABLE [dbo].[Chat] ADD  DEFAULT ((0)) FOR [is_read]
GO
ALTER TABLE [dbo].[Complins] ADD  DEFAULT (getdate()) FOR [created_at]
GO
ALTER TABLE [dbo].[Complins] ADD  DEFAULT ('In Progress') FOR [status]
GO
ALTER TABLE [dbo].[Notifications] ADD  DEFAULT (getdate()) FOR [created_at]
GO
ALTER TABLE [dbo].[Notifications_Apartment] ADD  DEFAULT ((2)) FOR [priority]
GO
ALTER TABLE [dbo].[Notifications_Apartment] ADD  DEFAULT (getdate()) FOR [created_at]
GO
ALTER TABLE [dbo].[Notifications_Users] ADD  DEFAULT ((2)) FOR [priority]
GO
ALTER TABLE [dbo].[Notifications_Users] ADD  DEFAULT (getdate()) FOR [created_at]
GO
ALTER TABLE [dbo].[Requests] ADD  DEFAULT (getdate()) FOR [sent_at]
GO
ALTER TABLE [dbo].[Users] ADD  DEFAULT (getdate()) FOR [created_at]
GO
ALTER TABLE [dbo].[Users] ADD  DEFAULT ((0)) FOR [canRate]
GO
ALTER TABLE [dbo].[Accepted_Requests]  WITH CHECK ADD FOREIGN KEY([RequestsId])
REFERENCES [dbo].[Requests] ([RequestsId])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Accepted_Requests]  WITH CHECK ADD FOREIGN KEY([user_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Apartment]  WITH CHECK ADD FOREIGN KEY([users_id])
REFERENCES [dbo].[Users] ([user_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Booked_Appart]  WITH CHECK ADD FOREIGN KEY([apartment_id])
REFERENCES [dbo].[Apartment] ([apartment_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Booked_Appart]  WITH CHECK ADD FOREIGN KEY([user_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Chat]  WITH CHECK ADD FOREIGN KEY([receiver_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Chat]  WITH CHECK ADD FOREIGN KEY([sender_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Complins]  WITH CHECK ADD FOREIGN KEY([users_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Fav_Apartment]  WITH CHECK ADD FOREIGN KEY([apartment_id])
REFERENCES [dbo].[Apartment] ([apartment_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Fav_Apartment]  WITH CHECK ADD FOREIGN KEY([user_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[GiftCard]  WITH CHECK ADD FOREIGN KEY([shopID])
REFERENCES [dbo].[Shop] ([shopID])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[GiftCard]  WITH CHECK ADD FOREIGN KEY([users_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Notifications]  WITH CHECK ADD FOREIGN KEY([admin_id])
REFERENCES [dbo].[Admin] ([admin_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Notifications_Apartment]  WITH CHECK ADD FOREIGN KEY([admin_id])
REFERENCES [dbo].[Admin] ([admin_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Notifications_Apartment]  WITH CHECK ADD FOREIGN KEY([booked_appartId])
REFERENCES [dbo].[Booked_Appart] ([booked_appartId])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Notifications_Users]  WITH CHECK ADD FOREIGN KEY([admin_id])
REFERENCES [dbo].[Admin] ([admin_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Notifications_Users]  WITH CHECK ADD FOREIGN KEY([user_id])
REFERENCES [dbo].[Users] ([user_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Offer]  WITH CHECK ADD FOREIGN KEY([shopID])
REFERENCES [dbo].[Shop] ([shopID])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Rate]  WITH CHECK ADD FOREIGN KEY([apartment_id])
REFERENCES [dbo].[Apartment] ([apartment_id])
ON DELETE CASCADE
GO
ALTER TABLE [dbo].[Rate]  WITH CHECK ADD FOREIGN KEY([users_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Recommendations]  WITH CHECK ADD FOREIGN KEY([shopID])
REFERENCES [dbo].[Shop] ([shopID])
GO
ALTER TABLE [dbo].[Recommendations]  WITH CHECK ADD FOREIGN KEY([user_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Requests]  WITH CHECK ADD FOREIGN KEY([receiver_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Requests]  WITH CHECK ADD FOREIGN KEY([sender_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Shop]  WITH CHECK ADD FOREIGN KEY([users_id])
REFERENCES [dbo].[Users] ([user_id])
GO
ALTER TABLE [dbo].[Complins]  WITH CHECK ADD CHECK  (([status]='Resolved' OR [status]='In Progress' OR [status]='Open'))
GO
ALTER TABLE [dbo].[Requests]  WITH CHECK ADD CHECK  (([RequestsStatis]='Rejected' OR [RequestsStatis]='Accepted' OR [RequestsStatis]='pending'))
GO
ALTER TABLE [dbo].[Users]  WITH CHECK ADD CHECK  (([Fixertype]='Cleaner' OR [Fixertype]='Electrician' OR [Fixertype]='Plumber' OR [Fixertype]='Hand Man'))
GO
ALTER TABLE [dbo].[Users]  WITH CHECK ADD CHECK  (([usertype]='ApartmentOwner' OR [usertype]='ShopOwner' OR [usertype]='Fixer' OR [usertype]='Studend'))
GO
USE [master]
GO
ALTER DATABASE [AlgoRent_oop] SET  READ_WRITE 
GO 
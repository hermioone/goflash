CREATE TABLE IF NOT EXISTS `users` (
  `id` VARCHAR(36) NOT NULL,
  `nickname` VARCHAR(255) DEFAULT NULL,
  `username` VARCHAR(255) NOT NULL,
  `password` VARCHAR(500) NOT NULL,
  `phone` VARCHAR(64) DEFAULT NULL,
  `email` VARCHAR(255) DEFAULT NULL,
  `actived` TINYINT(1) NOT NULL DEFAULT 1,
  `isCreator` TINYINT(1) NOT NULL DEFAULT 0,
  `earned` DOUBLE NOT NULL DEFAULT 0,
  `redeemed` DOUBLE NOT NULL DEFAULT 0,
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deletedAt` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_username` (`username`),
  UNIQUE KEY `uk_users_phone` (`phone`),
  UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rbac_roles` (
  `id` VARCHAR(36) NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `label` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `systemed` TINYINT(1) NOT NULL DEFAULT 0,
  `deletedAt` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rbac_roles_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rbac_permissions` (
  `id` VARCHAR(36) NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `label` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `rule` TEXT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rbac_permissions_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rbac_role_permissions` (
  `roleId` VARCHAR(36) NOT NULL,
  `permissionId` VARCHAR(36) NOT NULL,
  PRIMARY KEY (`roleId`, `permissionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rbac_user_roles` (
  `userId` VARCHAR(36) NOT NULL,
  `roleId` VARCHAR(36) NOT NULL,
  PRIMARY KEY (`userId`, `roleId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `rbac_user_permissions` (
  `userId` VARCHAR(36) NOT NULL,
  `permissionId` VARCHAR(36) NOT NULL,
  PRIMARY KEY (`userId`, `permissionId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_captchas` (
  `id` VARCHAR(36) NOT NULL,
  `code` VARCHAR(32) NOT NULL,
  `action` VARCHAR(64) NOT NULL,
  `value` VARCHAR(255) NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_captcha_lookup` (`value`, `action`, `code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `storage_medias` (
  `id` VARCHAR(36) NOT NULL,
  `file` VARCHAR(512) NOT NULL,
  `ext` VARCHAR(32) NOT NULL,
  `userId` VARCHAR(36) DEFAULT NULL,
  `memberId` VARCHAR(36) DEFAULT NULL,
  `brandId` VARCHAR(36) DEFAULT NULL,
  `dealId` VARCHAR(36) DEFAULT NULL,
  `bannerId` VARCHAR(36) DEFAULT NULL,
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_media_user` (`userId`),
  KEY `idx_media_member` (`memberId`),
  KEY `idx_media_brand` (`brandId`),
  KEY `idx_media_deal` (`dealId`),
  KEY `idx_media_banner` (`bannerId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_categories` (
  `id` VARCHAR(36) NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `icon` VARCHAR(512) DEFAULT NULL,
  `customOrder` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_brands` (
  `id` VARCHAR(36) NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_stores` (
  `id` VARCHAR(36) NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `script` VARCHAR(1024) NOT NULL,
  `cashbackSetting` DOUBLE NOT NULL DEFAULT 0,
  `country` VARCHAR(64) NOT NULL DEFAULT 'US',
  `allianceName` VARCHAR(255) NOT NULL DEFAULT '',
  `url` VARCHAR(1024) NOT NULL DEFAULT '',
  `logoId` VARCHAR(36) DEFAULT NULL,
  `backgroundId` VARCHAR(36) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_deals` (
  `id` VARCHAR(36) NOT NULL,
  `title` VARCHAR(512) NOT NULL,
  `description` LONGTEXT NOT NULL,
  `oldPrice` DOUBLE DEFAULT NULL,
  `price` DOUBLE NOT NULL DEFAULT 0,
  `link` VARCHAR(1024) NOT NULL,
  `isTop` TINYINT(1) NOT NULL DEFAULT 0,
  `endedAt` VARCHAR(64) DEFAULT NULL,
  `source` VARCHAR(255) NOT NULL DEFAULT 'amazon',
  `show` TINYINT(1) NOT NULL DEFAULT 1,
  `keywords` TEXT DEFAULT NULL,
  `customOrder` INT NOT NULL DEFAULT 0,
  `brandId` VARCHAR(36) NOT NULL,
  `storeId` VARCHAR(36) NOT NULL,
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_deal_brand` (`brandId`),
  KEY `idx_deal_store` (`storeId`),
  KEY `idx_deal_show_order` (`show`, `customOrder`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_deal_categories` (
  `dealId` VARCHAR(36) NOT NULL,
  `categoryId` VARCHAR(36) NOT NULL,
  PRIMARY KEY (`dealId`, `categoryId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_deal_favorites` (
  `dealId` VARCHAR(36) NOT NULL,
  `userId` VARCHAR(36) NOT NULL,
  PRIMARY KEY (`dealId`, `userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_banners` (
  `id` VARCHAR(36) NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `link` VARCHAR(1024) NOT NULL,
  `storeId` VARCHAR(36) DEFAULT NULL,
  `discountInfo` VARCHAR(255) NOT NULL DEFAULT '',
  `customOrder` INT NOT NULL DEFAULT 0,
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `shop_orders` (
  `id` VARCHAR(36) NOT NULL,
  `numerical` VARCHAR(255) NOT NULL,
  `amount` DOUBLE NOT NULL DEFAULT 0,
  `status` TINYINT(1) NOT NULL DEFAULT 0,
  `brandId` VARCHAR(36) DEFAULT NULL,
  `dealId` VARCHAR(36) DEFAULT NULL,
  `storeId` VARCHAR(36) NOT NULL,
  `userId` VARCHAR(36) NOT NULL,
  `createdAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_user` (`userId`),
  KEY `idx_order_store` (`storeId`),
  KEY `idx_order_brand` (`brandId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_pusheds` (
  `id` VARCHAR(36) NOT NULL,
  `dealId` VARCHAR(36) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pushed_deal` (`dealId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sys_configs` (
  `configKey` VARCHAR(128) NOT NULL,
  `configValue` TEXT NOT NULL,
  `updatedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`configKey`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

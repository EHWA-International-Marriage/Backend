CREATE TABLE users
(
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    login_id     VARCHAR(30)  NOT NULL,
    password     VARCHAR(60)  NOT NULL,
    name         VARCHAR(50)  NOT NULL,
    phone        VARCHAR(255) NOT NULL,
    phone_hash   CHAR(64)     NOT NULL,
    email        VARCHAR(500) NOT NULL,
    country      VARCHAR(20)  NOT NULL,
    role         VARCHAR(20)  NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    withdrawn_at DATETIME(6),
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_login_id (login_id),
    UNIQUE KEY uk_users_phone_hash (phone_hash)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE terms_agreements
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    type       VARCHAR(30) NOT NULL,
    version    VARCHAR(20) NOT NULL,
    agreed     BIT(1)      NOT NULL,
    agreed_at  DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_terms_agreements_user_type_version (user_id, type, version),
    CONSTRAINT fk_terms_agreements_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE consults
(
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    user_id           BIGINT,
    name              VARCHAR(50)  NOT NULL,
    phone             VARCHAR(255) NOT NULL,
    country           VARCHAR(20)  NOT NULL,
    content           TEXT         NOT NULL,
    status            VARCHAR(20)  NOT NULL,
    admin_memo        TEXT,
    privacy_agreed_at DATETIME(6)  NOT NULL,
    created_at        DATETIME(6)  NOT NULL,
    updated_at        DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_consults_status_created_at (status, created_at),
    CONSTRAINT fk_consults_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE boards
(
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    user_id          BIGINT       NOT NULL,
    type             VARCHAR(20)  NOT NULL,
    title            VARCHAR(200) NOT NULL,
    content          MEDIUMTEXT   NOT NULL,
    published_at     DATETIME(6),
    slug             VARCHAR(100),
    meta_title       VARCHAR(100),
    meta_description VARCHAR(200),
    og_image         VARCHAR(500),
    created_at       DATETIME(6)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_boards_slug (slug),
    KEY idx_boards_type_published_at (type, published_at),
    CONSTRAINT fk_boards_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE comments
(
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    board_id   BIGINT        NOT NULL,
    user_id    BIGINT        NOT NULL,
    content    VARCHAR(2000) NOT NULL,
    created_at DATETIME(6)   NOT NULL,
    updated_at DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_comments_board_id FOREIGN KEY (board_id) REFERENCES boards (id),
    CONSTRAINT fk_comments_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE showcases
(
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    type             VARCHAR(20)  NOT NULL,
    country          VARCHAR(20)  NOT NULL,
    visa_type        VARCHAR(20),
    title            VARCHAR(200) NOT NULL,
    summary          VARCHAR(500) NOT NULL,
    content          MEDIUMTEXT   NOT NULL,
    result           VARCHAR(200),
    published_at     DATETIME(6),
    slug             VARCHAR(100) NOT NULL,
    meta_title       VARCHAR(100),
    meta_description VARCHAR(200),
    og_image         VARCHAR(500),
    created_at       DATETIME(6)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_showcases_slug (slug),
    KEY idx_showcases_type_published_at (type, published_at)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE files
(
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL,
    board_id      BIGINT,
    showcase_id   BIGINT,
    object_key    VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    content_type  VARCHAR(100) NOT NULL,
    size          BIGINT       NOT NULL,
    sort_order    INT          NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_files_object_key (object_key),
    CONSTRAINT fk_files_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_files_board_id FOREIGN KEY (board_id) REFERENCES boards (id),
    CONSTRAINT fk_files_showcase_id FOREIGN KEY (showcase_id) REFERENCES showcases (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE slug_histories
(
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    target_type VARCHAR(20)  NOT NULL,
    target_id   BIGINT       NOT NULL,
    slug        VARCHAR(100) NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_slug_histories_target_type_slug (target_type, slug)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE country_statuses
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    country    VARCHAR(20) NOT NULL,
    status     VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_country_statuses_country (country)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE admin_logs
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    action     VARCHAR(50) NOT NULL,
    target_id  BIGINT      NOT NULL,
    ip         VARCHAR(45) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_admin_logs_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

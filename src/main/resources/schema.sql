
PRAGMA foreign_keys = ON;

-- 1. Users
CREATE TABLE IF NOT EXISTS users (
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL COLLATE NOCASE UNIQUE,
    phone_number TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,

    account_status TEXT NOT NULL DEFAULT 'PENDING_VERIFICATION'
        CHECK (account_status IN (
            'PENDING_VERIFICATION',
            'ACTIVE',
            'SUSPENDED',
            'CLOSED'
        )),

    verification_status TEXT NOT NULL DEFAULT 'PENDING'
        CHECK (verification_status IN (
            'PENDING',
            'APPROVED',
            'REJECTED'
        )),

    failed_login_attempts INTEGER NOT NULL DEFAULT 0
        CHECK (failed_login_attempts >= 0),

    locked_until TEXT,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- 2. Admins
CREATE TABLE IF NOT EXISTS admins (
    admin_id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL COLLATE NOCASE UNIQUE,
    password_hash TEXT NOT NULL,

    failed_login_attempts INTEGER NOT NULL DEFAULT 0
        CHECK (failed_login_attempts >= 0),

    locked_until TEXT
);


-- 3. Wallets
CREATE TABLE IF NOT EXISTS wallets (
    wallet_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL UNIQUE,

    balance_minor_units INTEGER NOT NULL DEFAULT 0
        CHECK (
            typeof(balance_minor_units) = 'integer'
            AND balance_minor_units >= 0
        ),

    currency TEXT NOT NULL DEFAULT 'EGP',

    status TEXT NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN (
            'ACTIVE',
            'FROZEN',
            'CLOSED'
        )),

    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT
);


-- 4. Bank Accounts
CREATE TABLE IF NOT EXISTS bank_accounts (
    bank_account_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    bank_name TEXT NOT NULL,
    account_number_masked TEXT NOT NULL,
    payment_token TEXT NOT NULL,

    status TEXT NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN (
            'ACTIVE',
            'INACTIVE'
        )),

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT
);


-- 5. Cards
CREATE TABLE IF NOT EXISTS cards (
    card_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,

    card_type TEXT NOT NULL
        CHECK (card_type IN (
            'DEBIT',
            'CREDIT'
        )),

    card_number_masked TEXT NOT NULL,
    expiry_date TEXT NOT NULL,
    payment_token TEXT NOT NULL,

    status TEXT NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN (
            'ACTIVE',
            'INACTIVE'
        )),

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT
);


-- 6. Identity Verifications
CREATE TABLE IF NOT EXISTS identity_verifications (
    verification_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    reviewed_by_admin_id INTEGER,
    document_type TEXT NOT NULL,
    document_reference TEXT NOT NULL,

    status TEXT NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'APPROVED',
            'REJECTED'
        )),

    submitted_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TEXT,
    review_reason TEXT,

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (reviewed_by_admin_id) REFERENCES admins(admin_id)
        ON DELETE SET NULL
);


-- 7. Transactions
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,

    source_wallet_id INTEGER,
    destination_wallet_id INTEGER,

    bank_account_id INTEGER,
    card_id INTEGER,

    amount_minor_units INTEGER NOT NULL
        CHECK (
            typeof(amount_minor_units) = 'integer'
            AND amount_minor_units > 0
        ),

    type TEXT NOT NULL
        CHECK (type IN (
            'TOP_UP',
            'WITHDRAWAL',
            'TRANSFER',
            'REFUND'
        )),

    status TEXT NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'COMPLETED',
            'FAILED',
            'REVERSED'
        )),

    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reference_number TEXT NOT NULL UNIQUE,

    is_suspicious INTEGER NOT NULL DEFAULT 0
        CHECK (is_suspicious IN (0, 1)),

    flag_reason TEXT,
    flagged_at TEXT,
    flagged_by_admin_id INTEGER,

    -- Validate the wallet and payment method for each transaction type
    CHECK (
        (
            type = 'TRANSFER'
            AND source_wallet_id IS NOT NULL
            AND destination_wallet_id IS NOT NULL
            AND bank_account_id IS NULL
            AND card_id IS NULL
        )
        OR
        (
            type = 'TOP_UP'
            AND source_wallet_id IS NULL
            AND destination_wallet_id IS NOT NULL
            AND (
                (bank_account_id IS NOT NULL AND card_id IS NULL)
                OR
                (bank_account_id IS NULL AND card_id IS NOT NULL)
            )
        )
        OR
        (
            type = 'WITHDRAWAL'
            AND source_wallet_id IS NOT NULL
            AND destination_wallet_id IS NULL
            AND bank_account_id IS NOT NULL
            AND card_id IS NULL
        )
        OR
        (
            type = 'REFUND'
            AND source_wallet_id IS NOT NULL
            AND destination_wallet_id IS NOT NULL
            AND bank_account_id IS NULL
            AND card_id IS NULL
        )
    ),

    -- Source and destination must be different wallets
    CHECK (
        source_wallet_id IS NULL
        OR destination_wallet_id IS NULL
        OR source_wallet_id <> destination_wallet_id
    ),

    -- Suspicious transaction information must be consistent
    CHECK (
        (
            is_suspicious = 0
            AND flag_reason IS NULL
            AND flagged_at IS NULL
            AND flagged_by_admin_id IS NULL
        )
        OR
        (
            is_suspicious = 1
            AND flag_reason IS NOT NULL
            AND length(trim(flag_reason)) > 0
            AND flagged_at IS NOT NULL
        )
    ),

    FOREIGN KEY (source_wallet_id) REFERENCES wallets(wallet_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (destination_wallet_id) REFERENCES wallets(wallet_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (bank_account_id) REFERENCES bank_accounts(bank_account_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (card_id) REFERENCES cards(card_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (flagged_by_admin_id) REFERENCES admins(admin_id)
        ON DELETE SET NULL
);


-- 8. Refund Requests
CREATE TABLE IF NOT EXISTS refund_requests (
    refund_request_id INTEGER PRIMARY KEY AUTOINCREMENT,

    user_id INTEGER NOT NULL,
    transaction_id INTEGER NOT NULL,

    refund_transaction_id INTEGER UNIQUE,

    reviewed_by_admin_id INTEGER,

    reason TEXT NOT NULL,

    status TEXT NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'APPROVED',
            'REJECTED'
        )),

    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decision_at TEXT,
    decision_note TEXT,

    CHECK (
        refund_transaction_id IS NULL
        OR refund_transaction_id <> transaction_id
    ),

    CHECK (
        refund_transaction_id IS NULL
        OR status = 'APPROVED'
    ),

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (refund_transaction_id) REFERENCES transactions(transaction_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (reviewed_by_admin_id) REFERENCES admins(admin_id)
        ON DELETE SET NULL
);


-- 9. Notifications
CREATE TABLE IF NOT EXISTS notifications (
    notification_id INTEGER PRIMARY KEY AUTOINCREMENT,

    user_id INTEGER NOT NULL,
    transaction_id INTEGER,

    channel TEXT NOT NULL
        CHECK (channel IN (
            'SMS',
            'EMAIL'
        )),

    message TEXT NOT NULL,

    status TEXT NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'SENT',
            'FAILED'
        )),

    sent_at TEXT,

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id)
        ON DELETE SET NULL
);


-- 10. Audit Logs
CREATE TABLE IF NOT EXISTS audit_logs (
    log_id INTEGER PRIMARY KEY AUTOINCREMENT,

    user_id INTEGER,
    admin_id INTEGER,
    target_user_id INTEGER,

    transaction_id INTEGER,
    refund_request_id INTEGER,

    action TEXT NOT NULL,

    actor_type TEXT NOT NULL
        CHECK (actor_type IN (
            'USER',
            'ADMIN',
            'SYSTEM'
        )),

    details TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Identify the actor who performed the action
    CHECK (
        (
            actor_type = 'USER'
            AND user_id IS NOT NULL
            AND admin_id IS NULL
        )
        OR
        (
            actor_type = 'ADMIN'
            AND admin_id IS NOT NULL
            AND user_id IS NULL
        )
        OR
        (
            actor_type = 'SYSTEM'
            AND user_id IS NULL
            AND admin_id IS NULL
        )
    ),

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (admin_id) REFERENCES admins(admin_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (target_user_id) REFERENCES users(user_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id)
        ON DELETE RESTRICT,

    FOREIGN KEY (refund_request_id) REFERENCES refund_requests(refund_request_id)
        ON DELETE RESTRICT
);


-- 11. OTP Verifications
CREATE TABLE IF NOT EXISTS otp_verifications (
    otp_id INTEGER PRIMARY KEY AUTOINCREMENT,

    user_id INTEGER,
    admin_id INTEGER,

    otp_hash TEXT NOT NULL,

    purpose TEXT NOT NULL
        CHECK (purpose IN (
            'LOGIN',
            'TRANSFER',
            'PASSWORD_RESET'
        )),

    channel TEXT NOT NULL
        CHECK (channel IN (
            'SMS',
            'EMAIL'
        )),

    expires_at TEXT NOT NULL,

    attempts INTEGER NOT NULL DEFAULT 0
        CHECK (attempts >= 0),

    used_at TEXT,
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- OTP must belong to exactly one user or one admin
    CHECK (
        (user_id IS NOT NULL AND admin_id IS NULL)
        OR
        (user_id IS NULL AND admin_id IS NOT NULL)
    ),

    FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE,

    FOREIGN KEY (admin_id) REFERENCES admins(admin_id)
        ON DELETE CASCADE
);


-- Indexes for commonly searched records

CREATE INDEX IF NOT EXISTS idx_bank_accounts_user
ON bank_accounts(user_id);

CREATE INDEX IF NOT EXISTS idx_cards_user
ON cards(user_id);

CREATE INDEX IF NOT EXISTS idx_identity_status
ON identity_verifications(status);

CREATE INDEX IF NOT EXISTS idx_identity_user
ON identity_verifications(user_id);

CREATE INDEX IF NOT EXISTS idx_transactions_source
ON transactions(source_wallet_id);

CREATE INDEX IF NOT EXISTS idx_transactions_destination
ON transactions(destination_wallet_id);

CREATE INDEX IF NOT EXISTS idx_transactions_suspicious
ON transactions(is_suspicious);

CREATE INDEX IF NOT EXISTS idx_refund_status
ON refund_requests(status);

CREATE INDEX IF NOT EXISTS idx_refund_user
ON refund_requests(user_id);

CREATE INDEX IF NOT EXISTS idx_refund_transaction
ON refund_requests(transaction_id);

-- Only one pending refund request is allowed per transaction
CREATE UNIQUE INDEX IF NOT EXISTS idx_one_pending_refund_per_transaction
ON refund_requests(transaction_id)
WHERE status = 'PENDING';

-- Only one successful refund is allowed per original transaction
CREATE UNIQUE INDEX IF NOT EXISTS idx_one_successful_refund_per_transaction
ON refund_requests(transaction_id)
WHERE refund_transaction_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_notifications_user
ON notifications(user_id);

CREATE INDEX IF NOT EXISTS idx_audit_created
ON audit_logs(created_at);

CREATE INDEX IF NOT EXISTS idx_audit_transaction
ON audit_logs(transaction_id);

CREATE INDEX IF NOT EXISTS idx_otp_user_purpose
ON otp_verifications(user_id, purpose);

CREATE INDEX IF NOT EXISTS idx_otp_admin_purpose
ON otp_verifications(admin_id, purpose);

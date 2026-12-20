-- SALE — سيل | Complete PostgreSQL + PostGIS Schema (27 Tables)
-- Currency Precision: EGP stored as NUMERIC(12, 2)
-- Geospatial: PostGIS GEOGRAPHY(POINT, 4326) for branches & areas

CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TYPE offer_status AS ENUM (
  'draft', 'pending_review', 'approved', 'published', 'rejected', 'paused', 'expired', 'suspended'
);

CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  email VARCHAR(255) UNIQUE,
  phone VARCHAR(30) UNIQUE,
  password_hash TEXT,
  display_name VARCHAR(120),
  is_guest BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at TIMESTAMPTZ
);

CREATE TABLE user_preferences (
  user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
  preferred_language VARCHAR(5) NOT NULL DEFAULT 'ar',
  gender_filter VARCHAR(16) NOT NULL DEFAULT 'ALL',
  age_brackets JSONB NOT NULL DEFAULT '[]'::jsonb,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE user_locations (
  user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
  selected_area_id VARCHAR(64),
  approx_point GEOGRAPHY(POINT, 4326),
  is_manual BOOLEAN NOT NULL DEFAULT TRUE,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
  -- Privacy rule: only current preference is stored; no movement history table exists.
);

CREATE TABLE merchants (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  business_name VARCHAR(200) NOT NULL,
  owner_name VARCHAR(150) NOT NULL,
  phone VARCHAR(30) NOT NULL,
  email VARCHAR(255) NOT NULL,
  tax_reg_number VARCHAR(64) NOT NULL,
  commercial_doc_url TEXT NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'pending',
  is_demo_data BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE merchant_users (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  merchant_id UUID NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash TEXT NOT NULL,
  role VARCHAR(32) NOT NULL DEFAULT 'owner',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE stores (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  merchant_id UUID NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
  name_ar VARCHAR(180) NOT NULL,
  name_en VARCHAR(180) NOT NULL,
  description_ar TEXT,
  description_en TEXT,
  logo_url TEXT,
  website_url TEXT,
  primary_category_id VARCHAR(32) NOT NULL,
  is_verified_by_sale BOOLEAN NOT NULL DEFAULT FALSE,
  is_demo_data BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE branches (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  store_id UUID NOT NULL REFERENCES stores(id) ON DELETE CASCADE,
  area_id VARCHAR(64) NOT NULL,
  branch_name_ar VARCHAR(150) NOT NULL,
  branch_name_en VARCHAR(150) NOT NULL,
  address_ar TEXT NOT NULL,
  address_en TEXT NOT NULL,
  location GEOGRAPHY(POINT, 4326) NOT NULL,
  phone VARCHAR(30),
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_branches_geo ON branches USING GIST (location);
CREATE INDEX idx_branches_area ON branches (area_id);

CREATE TABLE categories (
  id VARCHAR(64) PRIMARY KEY,
  parent_id VARCHAR(64) REFERENCES categories(id) ON DELETE CASCADE,
  name_ar VARCHAR(120) NOT NULL,
  name_en VARCHAR(120) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE products (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  store_id UUID NOT NULL REFERENCES stores(id) ON DELETE CASCADE,
  category_id VARCHAR(64) NOT NULL REFERENCES categories(id),
  name_ar VARCHAR(200) NOT NULL,
  name_en VARCHAR(200) NOT NULL,
  target_gender VARCHAR(16) NOT NULL DEFAULT 'UNISEX',
  min_age_months INT NOT NULL DEFAULT 3,
  max_age_months INT NOT NULL DEFAULT 1440
);

CREATE TABLE product_variants (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  size_label VARCHAR(40),
  color_label VARCHAR(60),
  sku VARCHAR(80)
);

CREATE TABLE offers (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  store_id UUID NOT NULL REFERENCES stores(id) ON DELETE CASCADE,
  product_id UUID REFERENCES products(id) ON DELETE SET NULL,
  title_ar VARCHAR(200) NOT NULL,
  title_en VARCHAR(200) NOT NULL,
  offer_type VARCHAR(32) NOT NULL,
  promo_badge_ar VARCHAR(120) NOT NULL,
  promo_badge_en VARCHAR(120) NOT NULL,
  original_price_egp NUMERIC(12, 2),
  current_price_egp NUMERIC(12, 2),
  coupon_code VARCHAR(40),
  terms_ar TEXT NOT NULL,
  terms_en TEXT NOT NULL,
  is_available BOOLEAN NOT NULL DEFAULT TRUE,
  status offer_status NOT NULL DEFAULT 'draft',
  is_admin_verified BOOLEAN NOT NULL DEFAULT FALSE,
  is_demo_data BOOLEAN NOT NULL DEFAULT FALSE,
  start_at TIMESTAMPTZ NOT NULL,
  end_at TIMESTAMPTZ NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_offers_status_end ON offers (status, end_at);

CREATE TABLE offer_media (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  offer_id UUID NOT NULL REFERENCES offers(id) ON DELETE CASCADE,
  media_url TEXT NOT NULL,
  sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE offer_branches (
  offer_id UUID NOT NULL REFERENCES offers(id) ON DELETE CASCADE,
  branch_id UUID NOT NULL REFERENCES branches(id) ON DELETE CASCADE,
  PRIMARY KEY (offer_id, branch_id)
);

CREATE TABLE offer_channels (
  offer_id UUID PRIMARY KEY REFERENCES offers(id) ON DELETE CASCADE,
  in_store BOOLEAN NOT NULL DEFAULT TRUE,
  online BOOLEAN NOT NULL DEFAULT FALSE,
  external_buy_url TEXT
);

CREATE TABLE offer_evidence (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  offer_id UUID NOT NULL REFERENCES offers(id) ON DELETE CASCADE,
  reviewed_by_admin_id UUID,
  verification_note TEXT,
  verified_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE favorites (
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  offer_id UUID NOT NULL REFERENCES offers(id) ON DELETE CASCADE,
  saved_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (user_id, offer_id)
);

CREATE TABLE merchant_plans (
  id VARCHAR(32) PRIMARY KEY, -- 'free', 'standard', 'vip'
  name_ar VARCHAR(100) NOT NULL,
  name_en VARCHAR(100) NOT NULL,
  monthly_price_egp NUMERIC(12, 2) NOT NULL CHECK (monthly_price_egp IN (0, 300, 500)),
  max_active_offers INT NOT NULL,
  max_branches INT NOT NULL,
  features_json JSONB NOT NULL
);

CREATE TABLE subscriptions (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  merchant_id UUID NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
  plan_id VARCHAR(32) NOT NULL REFERENCES merchant_plans(id),
  status VARCHAR(32) NOT NULL,
  starts_at TIMESTAMPTZ NOT NULL,
  ends_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE subscription_payments (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  merchant_id UUID NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
  requested_plan_id VARCHAR(32) NOT NULL REFERENCES merchant_plans(id),
  amount_egp NUMERIC(12, 2) NOT NULL,
  payment_method VARCHAR(50) NOT NULL,
  payment_reference VARCHAR(120) NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  reviewed_by_admin_id UUID,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE promoted_offers (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  offer_id UUID NOT NULL REFERENCES offers(id) ON DELETE CASCADE,
  placement VARCHAR(32) NOT NULL DEFAULT 'HOME_FEATURED_AD',
  starts_at TIMESTAMPTZ NOT NULL,
  ends_at TIMESTAMPTZ NOT NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE notifications (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  title_ar VARCHAR(180) NOT NULL,
  title_en VARCHAR(180) NOT NULL,
  body_ar TEXT NOT NULL,
  body_en TEXT NOT NULL,
  target_area_id VARCHAR(64),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE notification_preferences (
  user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
  marketing_opt_in BOOLEAN NOT NULL DEFAULT FALSE,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE reports (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  offer_id UUID NOT NULL REFERENCES offers(id) ON DELETE CASCADE,
  reporter_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
  reason VARCHAR(64) NOT NULL,
  details TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE analytics_events (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  event_type VARCHAR(40) NOT NULL,
  offer_id UUID REFERENCES offers(id) ON DELETE SET NULL,
  store_id UUID REFERENCES stores(id) ON DELETE SET NULL,
  area_id VARCHAR(64),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_analytics_event_type ON analytics_events (event_type, created_at);

CREATE TABLE admin_roles (
  id VARCHAR(32) PRIMARY KEY,
  title VARCHAR(80) NOT NULL,
  permissions_json JSONB NOT NULL
);

CREATE TABLE admin_users (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  name VARCHAR(120) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  role_id VARCHAR(32) NOT NULL REFERENCES admin_roles(id),
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE audit_logs (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  actor_email VARCHAR(255) NOT NULL,
  action_summary TEXT NOT NULL,
  target_entity_id VARCHAR(128) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

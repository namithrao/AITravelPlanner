-- Initialize database for local development
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create user_preferences table
CREATE TABLE IF NOT EXISTS user_preferences (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id VARCHAR(255) NOT NULL UNIQUE,
    max_budget DECIMAL(10,2),
    preferred_activities TEXT[],
    climate_preference VARCHAR(50),
    budget_importance DECIMAL(3,2) DEFAULT 0.25,
    activity_importance DECIMAL(3,2) DEFAULT 0.25,
    climate_importance DECIMAL(3,2) DEFAULT 0.25,
    accessibility_importance DECIMAL(3,2) DEFAULT 0.25,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert sample data for testing
INSERT INTO user_preferences (
    user_id, 
    max_budget, 
    preferred_activities, 
    climate_preference,
    budget_importance,
    activity_importance,
    climate_importance,
    accessibility_importance
) VALUES (
    'test-user-123',
    2500.00,
    ARRAY['beach', 'culture', 'adventure'],
    'tropical',
    0.30,
    0.30,
    0.25,
    0.15
) ON CONFLICT (user_id) DO NOTHING;

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_user_preferences_user_id ON user_preferences(user_id);
CREATE INDEX IF NOT EXISTS idx_user_preferences_activities ON user_preferences USING GIN(preferred_activities);
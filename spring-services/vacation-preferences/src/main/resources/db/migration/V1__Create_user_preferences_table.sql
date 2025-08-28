-- Create user preferences table for personal vacation optimizer
CREATE TABLE user_preferences (
    user_id VARCHAR(255) PRIMARY KEY,
    
    -- Budget constraints
    max_budget DECIMAL(10,2),
    ideal_budget DECIMAL(10,2),
    min_budget DECIMAL(10,2),
    
    -- Duration preferences
    max_days INTEGER,
    ideal_days INTEGER,
    min_days INTEGER,
    
    -- Travel style
    travel_style VARCHAR(20) CHECK (travel_style IN ('budget', 'comfort', 'luxury', 'adventure')),
    
    -- Special requirements
    accessibility_required BOOLEAN DEFAULT FALSE,
    
    -- Environmental preferences
    climate_preference VARCHAR(20) CHECK (climate_preference IN ('tropical', 'temperate', 'cold', 'varied', 'any')),
    
    -- Optimization weights (0.0 to 1.0)
    budget_importance DECIMAL(3,2) DEFAULT 0.70 CHECK (budget_importance >= 0 AND budget_importance <= 1),
    activity_importance DECIMAL(3,2) DEFAULT 0.80 CHECK (activity_importance >= 0 AND activity_importance <= 1),
    weather_importance DECIMAL(3,2) DEFAULT 0.60 CHECK (weather_importance >= 0 AND weather_importance <= 1),
    convenience_importance DECIMAL(3,2) DEFAULT 0.50 CHECK (convenience_importance >= 0 AND convenience_importance <= 1),
    
    -- User profile
    home_location VARCHAR(100),
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 1 NOT NULL
);

-- Create activity preferences tables
CREATE TABLE user_preferred_activities (
    user_id VARCHAR(255) NOT NULL,
    activity VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user_preferences(user_id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, activity)
);

CREATE TABLE user_avoided_activities (
    user_id VARCHAR(255) NOT NULL,
    activity VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user_preferences(user_id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, activity)
);

-- Create dietary restrictions table
CREATE TABLE user_dietary_restrictions (
    user_id VARCHAR(255) NOT NULL,
    restriction VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user_preferences(user_id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, restriction)
);

-- Create language preferences table
CREATE TABLE user_language_preferences (
    user_id VARCHAR(255) NOT NULL,
    language VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user_preferences(user_id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, language)
);

-- Create passport countries table
CREATE TABLE user_passport_countries (
    user_id VARCHAR(255) NOT NULL,
    country_code VARCHAR(3) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user_preferences(user_id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, country_code)
);

-- Create indexes for better query performance
CREATE INDEX idx_user_preferences_travel_style ON user_preferences(travel_style);
CREATE INDEX idx_user_preferences_budget ON user_preferences(ideal_budget, max_budget);
CREATE INDEX idx_user_preferences_updated_at ON user_preferences(updated_at);
CREATE INDEX idx_user_preferences_accessibility ON user_preferences(accessibility_required);
CREATE INDEX idx_user_preferred_activities_activity ON user_preferred_activities(activity);

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_user_preferences_updated_at
    BEFORE UPDATE ON user_preferences
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
const TOOL = [
  "get-user-preferences",
  "Retrieves user's personal vacation preferences and constraints for vacation planning.",
  async (ctx) => {
    const userId = ctx.authInfo.user_id || ctx.authInfo.user_name;
    const springBootUrl = process.env.SPRING_BOOT_SERVICE_URL || "http://localhost:8080";
    
    try {
      // Try to fetch preferences from Spring Boot service with correlation ID
      const correlationId = `mcp-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
      const response = await fetch(`${springBootUrl}/api/preferences/${userId}`, {
        headers: {
          'Authorization': `Bearer ${ctx.authInfo.token}`,
          'Content-Type': 'application/json',
          'X-Correlation-ID': correlationId,
          'User-Agent': 'vacation-optimizer-mcp/1.0.0'
        },
        timeout: 5000 // 5 second timeout
      });
      
      if (response.ok) {
        const preferences = await response.json();
        return {
          content: [
            {
              type: "text",
              text: `Personal vacation preferences for user ${userId}:
Budget Range: $${preferences.minBudget || 500} - $${preferences.maxBudget || 5000}
Preferred Budget: $${preferences.idealBudget || 2000}
Max Travel Days: ${preferences.maxDays || 14}
Preferred Duration: ${preferences.idealDays || 7} days
Travel Style: ${preferences.travelStyle || 'comfort'}
Preferred Activities: ${preferences.preferredActivities?.join(', ') || 'beach, culture, food'}
Avoided Activities: ${preferences.avoidedActivities?.join(', ') || 'none'}
Climate Preference: ${preferences.climatePreference || 'temperate'}
Accessibility Needs: ${preferences.accessibilityRequired ? 'Yes' : 'No'}
Dietary Restrictions: ${preferences.dietaryRestrictions?.join(', ') || 'none'}
Language Preferences: ${preferences.languagePreferences?.join(', ') || 'English'}

Optimization Weights:
- Budget Importance: ${Math.round((preferences.budgetImportance || 0.7) * 100)}%
- Activity Match: ${Math.round((preferences.activityImportance || 0.8) * 100)}%
- Weather/Climate: ${Math.round((preferences.weatherImportance || 0.6) * 100)}%`
            }
          ]
        };
      } else {
        console.log("Spring Boot service unavailable, using default preferences");
        return getDefaultPreferences(userId);
      }
    } catch (error) {
      console.log("Error fetching preferences from Spring Boot service:", error.message);
      return getDefaultPreferences(userId);
    }
  }
];

function getDefaultPreferences(userId) {
  return {
    content: [
      {
        type: "text",
        text: `Default vacation preferences for user ${userId}:
Budget Range: $500 - $3000
Preferred Budget: $1500
Max Travel Days: 10
Preferred Duration: 7 days
Travel Style: comfort
Preferred Activities: beach, culture, food, sightseeing
Avoided Activities: extreme sports
Climate Preference: temperate
Accessibility Needs: No
Dietary Restrictions: none
Language Preferences: English

Note: These are default preferences. User can customize these through the preferences API.

Optimization Weights:
- Budget Importance: 70%
- Activity Match: 80%
- Weather/Climate: 60%`
      }
    ]
  };
}

export default TOOL;

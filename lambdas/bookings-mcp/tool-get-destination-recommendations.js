const TOOL = [
  "get-destination-recommendations",
  "Provides AI-powered destination recommendations based on user preferences, budget, and travel dates.",
  async (ctx) => {
    const { budget, activities, travelStyle, season, duration } = ctx.params;
    const userId = ctx.authInfo.user_id || ctx.authInfo.user_name;
    const springBootUrl = process.env.SPRING_BOOT_SERVICE_URL || "http://localhost:8080";
    
    try {
      // Add correlation ID and enhanced headers for tracing
      const correlationId = `mcp-destinations-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
      const response = await fetch(`${springBootUrl}/api/destinations/match`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${ctx.authInfo.token}`,
          'Content-Type': 'application/json',
          'X-Correlation-ID': correlationId,
          'User-Agent': 'vacation-optimizer-mcp/1.0.0'
        },
        body: JSON.stringify({
          userId: userId,
          criteria: {
            budget: budget,
            preferredActivities: activities,
            travelStyle: travelStyle,
            season: season,
            duration: duration
          }
        }),
        timeout: 10000
      });
      
      if (response.ok) {
        const recommendations = await response.json();
        return {
          content: [
            {
              type: "text",
              text: `🌍 Personalized Destination Recommendations:

${recommendations.destinations?.map((dest, index) => `
${index + 1}. ${dest.name} ${dest.country ? `(${dest.country})` : ''}
   Match Score: ${dest.matchScore}/100
   Estimated Cost: $${dest.estimatedCost} for ${dest.duration || duration || 7} days
   
   Why it's perfect for you:
   ${dest.reasons?.map(reason => `   • ${reason}`).join('\n') || '   • Great match for your preferences'}
   
   Best for: ${dest.activities?.join(', ') || 'Various activities'}
   Climate: ${dest.climate || 'Pleasant'}
   Best time to visit: ${dest.bestTime || 'Year-round'}
   
   💡 ${dest.tip || 'Book in advance for best deals'}
`).join('\n') || 'No specific recommendations available'}

🎯 Based on your preferences:
- Budget Range: $${budget || 'Not specified'}
- Travel Style: ${travelStyle || 'Comfort'}
- Preferred Activities: ${Array.isArray(activities) ? activities.join(', ') : activities || 'Various'}
- Duration: ${duration || 7} days

💰 Budget-Friendly Alternatives:
${recommendations.budgetAlternatives?.map(alt => `- ${alt.name}: $${alt.cost} (${alt.savings} savings)`).join('\n') || '- Consider shoulder season travel\n- Look for package deals'}

🌟 Upgrade Options:
${recommendations.luxuryOptions?.map(lux => `- ${lux.name}: $${lux.cost} (${lux.upgrade})`).join('\n') || '- Premium accommodations available\n- Private tours and experiences'}`
            }
          ]
        };
      } else {
        return getBasicRecommendations(budget, activities, travelStyle, season, duration);
      }
    } catch (error) {
      console.log("Error getting destination recommendations:", error.message);
      return getBasicRecommendations(budget, activities, travelStyle, season, duration);
    }
  }
];

function getBasicRecommendations(budget, activities, travelStyle, season, duration) {
  const budgetNum = budget || 2000;
  const days = duration || 7;
  const style = travelStyle || 'comfort';
  
  let recommendations = [];
  
  // Budget-based recommendations
  if (budgetNum <= 1000) {
    recommendations.push({
      name: "Mexico Beach Towns",
      cost: 800,
      description: "Beautiful beaches, affordable food, rich culture",
      activities: ["beach", "culture", "food"]
    });
    recommendations.push({
      name: "Eastern Europe Cities",
      cost: 900,
      description: "Historic cities, great value, amazing architecture",
      activities: ["culture", "history", "food"]
    });
  } else if (budgetNum <= 2500) {
    recommendations.push({
      name: "Costa Rica",
      cost: 1800,
      description: "Adventure activities, beautiful nature, eco-tourism",
      activities: ["adventure", "nature", "beach"]
    });
    recommendations.push({
      name: "Portugal",
      cost: 2200,
      description: "Charming cities, great food, beautiful coastline",
      activities: ["culture", "beach", "food"]
    });
    recommendations.push({
      name: "Thailand",
      cost: 1600,
      description: "Exotic culture, delicious food, tropical paradise",
      activities: ["beach", "culture", "food", "adventure"]
    });
  } else {
    recommendations.push({
      name: "Japan",
      cost: 3500,
      description: "Unique culture, excellent service, incredible food",
      activities: ["culture", "food", "technology"]
    });
    recommendations.push({
      name: "New Zealand",
      cost: 4000,
      description: "Stunning landscapes, adventure activities, friendly locals",
      activities: ["adventure", "nature", "culture"]
    });
    recommendations.push({
      name: "Iceland",
      cost: 3200,
      description: "Dramatic landscapes, hot springs, Northern Lights",
      activities: ["nature", "adventure", "photography"]
    });
  }
  
  return {
    content: [
      {
        type: "text",
        text: `🌍 Basic Destination Recommendations (Spring Boot service unavailable):

Based on your criteria:
- Budget: $${budgetNum}
- Duration: ${days} days
- Style: ${style}
- Activities: ${Array.isArray(activities) ? activities.join(', ') : activities || 'Various'}

${recommendations.map((dest, index) => `
${index + 1}. ${dest.name}
   Estimated Cost: $${dest.cost} for ${days} days
   Perfect for: ${dest.activities.join(', ')}
   ${dest.description}
`).join('')}

💡 General Tips:
- Book flights 6-8 weeks in advance for best prices
- Consider traveling during shoulder season (spring/fall)
- Look for package deals combining flights and hotels
- Use travel apps to find local restaurant and activity deals
- Consider travel insurance for international trips

🌟 Activity-Based Suggestions:
${activities?.includes('beach') ? '• Beach lovers: Consider Southeast Asia, Caribbean, or Mediterranean\n' : ''}${activities?.includes('culture') ? '• Culture enthusiasts: Europe, Asia, or South America offer rich experiences\n' : ''}${activities?.includes('adventure') ? '• Adventure seekers: New Zealand, Costa Rica, or Patagonia\n' : ''}${activities?.includes('food') ? '• Food lovers: Italy, Japan, or Mexico for culinary experiences\n' : ''}

Note: Connect to the Spring Boot service for personalized AI-powered recommendations.`
      }
    ]
  };
}

export default TOOL;
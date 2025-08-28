const TOOL = [
  "optimize-vacation-budget",
  "Optimizes vacation options within the user's budget constraints to maximize value and satisfaction.",
  async (ctx) => {
    const { destination, duration, activities, maxBudget } = ctx.params;
    const userId = ctx.authInfo.user_id || ctx.authInfo.user_name;
    const springBootUrl = process.env.SPRING_BOOT_SERVICE_URL || "http://localhost:8080";
    
    try {
      // Add correlation ID and enhanced headers
      const correlationId = `mcp-optimize-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
      const response = await fetch(`${springBootUrl}/api/vacation/optimize`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${ctx.authInfo.token}`,
          'Content-Type': 'application/json',
          'X-Correlation-ID': correlationId,
          'User-Agent': 'vacation-optimizer-mcp/1.0.0'
        },
        body: JSON.stringify({
          userId: userId,
          vacationPlan: {
            destination: destination,
            duration: duration,
            activities: activities,
            estimatedCost: maxBudget
          }
        }),
        timeout: 15000
      });
      
      if (response.ok) {
        const optimization = await response.json();
        return {
          content: [
            {
              type: "text",
              text: `Budget Optimization Results for ${destination || 'your destination'}:

💰 Budget Breakdown:
Total Budget: $${optimization.totalBudget || maxBudget}
Recommended Allocation:
- Accommodation: $${optimization.accommodation || 0} (${optimization.accommodationPercent || 0}%)
- Transportation: $${optimization.transportation || 0} (${optimization.transportationPercent || 0}%)
- Activities: $${optimization.activities || 0} (${optimization.activitiesPercent || 0}%)
- Food & Dining: $${optimization.food || 0} (${optimization.foodPercent || 0}%)
- Miscellaneous: $${optimization.miscellaneous || 0} (${optimization.miscellaneousPercent || 0}%)

🎯 Optimization Score: ${optimization.optimizationScore || 0}/100

✨ Value Enhancement Suggestions:
${optimization.suggestions?.map(suggestion => `- ${suggestion}`).join('\n') || '- Book accommodations in advance for better rates\n- Consider traveling during shoulder season\n- Look for package deals combining flights and hotels'}

🏆 Best Value Options:
${optimization.recommendations?.map(rec => `- ${rec.type}: ${rec.description} (Est. $${rec.cost})`).join('\n') || '- Mid-range hotel in central location\n- Local transportation passes\n- Mix of paid attractions and free activities'}

📅 Timing Recommendations:
${optimization.timingAdvice || 'Book flights 6-8 weeks in advance for best prices'}

💡 Money-Saving Tips:
${optimization.savingTips?.join('\n') || '- Use hotel loyalty programs\n- Eat at local restaurants instead of tourist areas\n- Book activities directly with providers'}`
            }
          ]
        };
      } else {
        return getBasicOptimization(destination, duration, maxBudget);
      }
    } catch (error) {
      console.log("Error optimizing vacation budget:", error.message);
      return getBasicOptimization(destination, duration, maxBudget);
    }
  }
];

function getBasicOptimization(destination, duration, maxBudget) {
  const budget = maxBudget || 2000;
  const days = duration || 7;
  
  // Basic budget allocation percentages
  const accommodation = Math.round(budget * 0.35);
  const transportation = Math.round(budget * 0.25);
  const activities = Math.round(budget * 0.20);
  const food = Math.round(budget * 0.15);
  const miscellaneous = budget - (accommodation + transportation + activities + food);
  
  return {
    content: [
      {
        type: "text",
        text: `Basic Budget Optimization (Spring Boot service unavailable):

💰 Budget Breakdown for ${destination || 'your destination'} (${days} days):
Total Budget: $${budget}

Recommended Allocation:
- Accommodation: $${accommodation} (35%) - ~$${Math.round(accommodation/days)}/night
- Transportation: $${transportation} (25%) - flights, local transport
- Activities: $${activities} (20%) - attractions, tours, experiences
- Food & Dining: $${food} (15%) - ~$${Math.round(food/days)}/day
- Miscellaneous: $${miscellaneous} (5%) - shopping, emergencies

✨ General Money-Saving Tips:
- Book accommodations and flights in advance
- Travel during shoulder season for better rates
- Use public transportation when possible
- Mix expensive attractions with free activities
- Eat at local restaurants away from tourist areas
- Look for city passes that include multiple attractions

💡 Value Enhancement:
- Consider staying slightly outside city center for better accommodation value
- Book package deals when available
- Use travel reward credit cards
- Check for group discounts on activities

Note: Connect to the Spring Boot service for personalized optimization based on your preferences.`
      }
    ]
  };
}

export default TOOL;
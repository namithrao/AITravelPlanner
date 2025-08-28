const TOOL = [
  "validate-vacation-plan",
  "Validates a vacation plan against user's personal preferences and constraints.",
  async (ctx) => {
    const { vacationPlan } = ctx.params;
    const userId = ctx.authInfo.user_id || ctx.authInfo.user_name;
    const springBootUrl = process.env.SPRING_BOOT_SERVICE_URL || "http://localhost:8080";
    
    if (!vacationPlan) {
      return {
        content: [
          {
            type: "text",
            text: "Error: Please provide a vacation plan to validate. Include destination, duration, activities, and estimated cost."
          }
        ]
      };
    }
    
    try {
      // Add correlation ID for distributed tracing
      const correlationId = `mcp-validate-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;
      const response = await fetch(`${springBootUrl}/api/vacation/validate`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${ctx.authInfo.token}`,
          'Content-Type': 'application/json',
          'X-Correlation-ID': correlationId,
          'User-Agent': 'vacation-optimizer-mcp/1.0.0'
        },
        body: JSON.stringify({
          userId: userId,
          vacationPlan: vacationPlan
        }),
        timeout: 10000
      });
      
      if (response.ok) {
        const validation = await response.json();
        return {
          content: [
            {
              type: "text",
              text: `Vacation Plan Validation Results:

Plan Compatibility: ${validation.isValid ? '✅ VALID' : '❌ ISSUES FOUND'}
Overall Score: ${validation.score || 0}/100

Budget Analysis:
- Estimated Cost: $${validation.estimatedCost || 'Unknown'}
- Budget Status: ${validation.budgetStatus || 'Unknown'}
- Budget Utilization: ${validation.budgetUtilization || 0}%

Preference Matching:
- Activity Match: ${validation.activityMatch || 0}%
- Climate Suitability: ${validation.climateSuitability || 0}%
- Duration Preference: ${validation.durationMatch || 0}%

${validation.issues && validation.issues.length > 0 ? `
Issues Found:
${validation.issues.map(issue => `- ${issue}`).join('\n')}
` : ''}

${validation.recommendations && validation.recommendations.length > 0 ? `
Recommendations:
${validation.recommendations.map(rec => `- ${rec}`).join('\n')}
` : ''}

${validation.isValid ? 'This vacation plan aligns well with your preferences!' : 'Consider the recommendations above to improve your vacation plan.'}`
            }
          ]
        };
      } else {
        return getBasicValidation(vacationPlan, userId);
      }
    } catch (error) {
      console.log("Error validating vacation plan:", error.message);
      return getBasicValidation(vacationPlan, userId);
    }
  }
];

function getBasicValidation(vacationPlan, userId) {
  // Basic client-side validation fallback
  const plan = vacationPlan.toLowerCase();
  let score = 70; // Base score
  let issues = [];
  let recommendations = [];
  
  // Basic budget check
  const costMatch = plan.match(/\$(\d+)/);
  const cost = costMatch ? parseInt(costMatch[1]) : null;
  
  if (cost) {
    if (cost > 5000) {
      issues.push("Cost exceeds typical budget range");
      recommendations.push("Consider more budget-friendly options or reduce trip duration");
      score -= 20;
    } else if (cost < 500) {
      recommendations.push("You might be able to upgrade your accommodations or activities within budget");
      score += 10;
    }
  }
  
  // Basic activity check
  if (plan.includes('extreme') || plan.includes('dangerous')) {
    issues.push("Plan includes high-risk activities");
    recommendations.push("Ensure proper insurance and safety measures are in place");
    score -= 10;
  }
  
  if (plan.includes('beach') || plan.includes('mountain') || plan.includes('culture')) {
    score += 10;
  }
  
  return {
    content: [
      {
        type: "text",
        text: `Basic Vacation Plan Validation (Spring Boot service unavailable):

Plan Compatibility: ${score >= 60 ? '✅ VALID' : '❌ NEEDS REVIEW'}
Estimated Score: ${score}/100

${cost ? `Estimated Cost: $${cost}` : 'Cost: Not specified'}

${issues.length > 0 ? `
Potential Issues:
${issues.map(issue => `- ${issue}`).join('\n')}
` : ''}

${recommendations.length > 0 ? `
Recommendations:
${recommendations.map(rec => `- ${rec}`).join('\n')}
` : ''}

Note: For detailed validation, ensure the Spring Boot preferences service is available.`
      }
    ]
  };
}

export default TOOL;
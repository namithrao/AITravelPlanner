import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import packageInfo from './package.json' with { type: 'json'};
import toolBookHotel from './tool-book-hotel.js';
import toolBookCar from './tool-book-car.js';
import toolGetAvailableCars from './tool-get-available-cars.js';
import toolGetUserPreferences from './tool-get-user-preferences.js';
import toolValidateVacationPlan from './tool-validate-vacation-plan.js';
import toolOptimizeVacationBudget from './tool-optimize-vacation-budget.js';
import toolGetDestinationRecommendations from './tool-get-destination-recommendations.js';

const create = () => {
  const mcpServer = new McpServer({
    name: `vacation-optimizer-mcp`,
    version: packageInfo.version
  }, {
    capabilities: {
      tools: {}
    },
    instructions: `
This Personal Vacation Optimizer MCP Server provides:
1. Personal vacation preference management and retrieval
2. Vacation plan validation against user preferences and budget constraints
3. Budget optimization tools to maximize vacation value
4. AI-powered destination recommendations based on user preferences
5. Hotel and car rental booking capabilities
6. Integration with Spring Boot microservice for advanced optimization algorithms
`
  });

  // Personal vacation optimization tools
  mcpServer.tool(...toolGetUserPreferences);
  mcpServer.tool(...toolValidateVacationPlan);
  mcpServer.tool(...toolOptimizeVacationBudget);
  mcpServer.tool(...toolGetDestinationRecommendations);
  
  // Booking tools
  mcpServer.tool(...toolBookHotel);
  mcpServer.tool(...toolBookCar);
  mcpServer.tool(...toolGetAvailableCars);

  return mcpServer
};

export default { create };

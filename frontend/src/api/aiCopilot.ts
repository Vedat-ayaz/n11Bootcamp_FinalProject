import apiClient from './client';
import type { IncidentAnalysisRequest, IncidentAnalysisResponse, HealthSnapshot } from '../types/aiCopilot';

export const aiCopilotApi = {
  analyzeIncident: async (request: IncidentAnalysisRequest): Promise<IncidentAnalysisResponse> => {
    // Gateway: /api/v1/admin/ai/** → ai-copilot-service
    // apiClient base = /api, so we need /v1/admin/ai/...
    const { data } = await apiClient.post<IncidentAnalysisResponse>('/v1/admin/ai/incident-analysis', request);
    return data;
  },

  getHealthSnapshot: async (): Promise<HealthSnapshot> => {
    const { data } = await apiClient.get<HealthSnapshot>('/v1/admin/ai/health-snapshot');
    return data;
  }
};

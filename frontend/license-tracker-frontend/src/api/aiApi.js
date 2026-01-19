import axiosInstance from './axiosConfig';

export const askAI = (prompt) => {
  return axiosInstance.post('/api/ai/query', {
    prompt,
  });
};

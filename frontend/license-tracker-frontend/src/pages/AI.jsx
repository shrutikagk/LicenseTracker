import { useState } from 'react';
import { askAI } from '../api/aiApi';

function AIAssistant() {
  const [prompt, setPrompt] = useState('');
  const [response, setResponse] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleAsk = async () => {
    if (!prompt.trim()) return;

    try {
      setLoading(true);
      const res = await askAI(prompt);
      setResponse(res.data);
    } catch (err) {
      alert('AI request failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ padding: 20, maxWidth: 900 }}>
      <h2>AI Assistant</h2>

      <textarea
        value={prompt}
        onChange={(e) => setPrompt(e.target.value)}
        placeholder="Ask something like: Show licenses expiring in 15 days"
        style={{
          width: '100%',
          minHeight: 80,
          padding: 10,
          fontSize: 14
        }}
      />

      <button
        onClick={handleAsk}
        disabled={loading}
        style={{ marginTop: 10 }}
      >
        {loading ? 'Thinking…' : 'Ask AI'}
      </button>

      {/* ===================== AI RESPONSE ===================== */}
      {response && (
        <div style={{ marginTop: 25 }}>

          {/* 🔹 SUMMARY */}
          <h3>AI Summary</h3>
          <p style={{ lineHeight: 1.6 }}>
            {response.summary || 'No summary available'}
          </p>

          {/* 🔹 DATA */}
          {response.data && Object.keys(response.data).length > 0 && (
            <>
              <h4>Details</h4>
              <ul>
                {Object.entries(response.data).map(([key, value]) => (
                  <li key={key}>
                    <strong>{key}</strong>: {value}
                  </li>
                ))}
              </ul>
            </>
          )}

          {/* 🔹 RECOMMENDATIONS */}
          {response.recommendations && response.recommendations.length > 0 && (
            <>
              <h4>Recommended Actions</h4>
              <ul>
                {response.recommendations.map((rec, idx) => (
                  <li key={idx}>{rec}</li>
                ))}
              </ul>
            </>
          )}
        </div>
      )}
    </div>
  );
}

export default AIAssistant;

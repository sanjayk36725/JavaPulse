const API = '/api/v1';
const $ = (selector) => document.querySelector(selector);

function showToast(message) {
  const toast = $('#toast');
  toast.textContent = message;
  toast.classList.add('show');
  window.setTimeout(() => toast.classList.remove('show'), 2600);
}

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, (char) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  })[char]);
}

function renderJobs(jobs) {
  $('#metric-total').textContent = jobs.length;
  $('#metric-running').textContent = jobs.filter(j => j.status === 'RUNNING').length;
  $('#metric-succeeded').textContent = jobs.filter(j => j.status === 'SUCCEEDED').length;
  $('#metric-failed').textContent = jobs.filter(j => j.status === 'FAILED').length;

  const body = $('#jobs-table');
  if (!jobs.length) {
    body.innerHTML = '<tr><td colspan="6" class="empty-state">No jobs yet. Submit your first job.</td></tr>';
    return;
  }
  body.innerHTML = jobs.map(job => {
    const detail = job.result || job.error || '—';
    const canCancel = ['QUEUED', 'RETRY_WAIT'].includes(job.status);
    const canRetry = job.status === 'FAILED';
    return `<tr>
      <td><span class="job-name">${escapeHtml(job.name)}</span><span class="job-id">${escapeHtml(job.id.slice(0, 8))}</span></td>
      <td class="priority">${escapeHtml(job.priority)}</td>
      <td><span class="status ${escapeHtml(job.status)}">${escapeHtml(job.status)}</span></td>
      <td>${job.attempt}/${job.maxAttempts}</td>
      <td title="${escapeHtml(detail)}">${escapeHtml(detail.length > 34 ? detail.slice(0, 34) + '…' : detail)}</td>
      <td>${canCancel ? `<button class="action-button" data-cancel="${escapeHtml(job.id)}">Cancel</button>` : ''}
        ${canRetry ? `<button class="action-button" data-retry="${escapeHtml(job.id)}">Retry</button>` : ''}</td>
    </tr>`;
  }).join('');
}

async function refreshJobs() {
  try {
    const [jobsResponse, healthResponse] = await Promise.all([
      fetch(`${API}/jobs`),
      fetch(`${API}/health`)
    ]);
    if (!jobsResponse.ok || !healthResponse.ok) throw new Error('API request failed');
    renderJobs(await jobsResponse.json());
    $('#engine-status').textContent = 'Online';
  } catch (error) {
    $('#engine-status').textContent = 'Offline';
    $('#jobs-table').innerHTML = '<tr><td colspan="6" class="empty-state">Cannot reach the JavaPulse API. Check that the backend is running.</td></tr>';
  }
}

$('#job-form').addEventListener('submit', async (event) => {
  event.preventDefault();
  const button = event.currentTarget.querySelector('button[type="submit"]');
  const message = $('#form-message');
  let payload;
  try {
    payload = JSON.parse($('#job-payload').value || '{}');
    if (payload === null || Array.isArray(payload) || typeof payload !== 'object') {
      throw new Error('Payload must be a JSON object.');
    }
  } catch (error) {
    message.textContent = error.message || 'Invalid JSON payload.';
    message.style.color = 'var(--red)';
    return;
  }

  button.disabled = true;
  message.textContent = 'Submitting…';
  try {
    const response = await fetch(`${API}/jobs`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: $('#job-name').value,
        handler: $('#job-handler').value,
        payload,
        priority: $('#job-priority').value,
        maxAttempts: Number($('#job-attempts').value)
      })
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || 'Could not submit job');
    message.style.color = 'var(--green)';
    message.textContent = `Job accepted: ${data.id.slice(0, 8)}`;
    event.currentTarget.reset();
    $('#job-payload').value = '{ "message": "Hello JavaPulse" }';
    showToast('Job submitted successfully');
    await refreshJobs();
  } catch (error) {
    message.style.color = 'var(--red)';
    message.textContent = error.message;
  } finally {
    button.disabled = false;
  }
});

$('#jobs-table').addEventListener('click', async (event) => {
  const cancelButton = event.target.closest('[data-cancel]');
  const retryButton = event.target.closest('[data-retry]');
  if (!cancelButton && !retryButton) return;
  const isRetry = Boolean(retryButton);
  const jobId = isRetry ? retryButton.dataset.retry : cancelButton.dataset.cancel;
  try {
    const action = isRetry ? 'retry' : 'cancel';
    const response = await fetch(`${API}/jobs/${jobId}/${action}`, { method: 'POST' });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || `Unable to ${action} job`);
    showToast(isRetry ? 'Job queued for retry' : 'Job cancelled');
    await refreshJobs();
  } catch (error) {
    showToast(error.message);
  }
});

$('#refresh-button').addEventListener('click', refreshJobs);
refreshJobs();
window.setInterval(refreshJobs, 3000);

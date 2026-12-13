(() => {
  const $ = (id) => document.getElementById(id);
  const api = '/api/academics';
  const showMessage = (id, message) => {
    const node = $(id);
    node.textContent = message || '';
    node.hidden = !message;
  };
  const request = async (url, options = {}) => {
    const response = await fetch(url, options);
    if (!response.ok) {
      let message = 'Request failed. Please check the information and try again.';
      try { const body = await response.json(); if (body.message) message = body.message; } catch {}
      throw new Error(message);
    }
    if (response.status === 204) return null;
    return response.json();
  };
  const fillStudentOptions = async () => {
    const students = await request('/api/students');
    for (const id of ['marks-student', 'attendance-student']) {
      const select = $(id);
      select.replaceChildren(new Option('Choose a student', ''));
      students.forEach((student) => select.add(new Option(
        student.name + ' — #' + student.id, String(student.id)
      )));
    }
  };
  const renderRows = (tbodyId, emptyId, rows, makeCells) => {
    const tbody = $(tbodyId);
    tbody.replaceChildren();
    $(emptyId).hidden = rows.length > 0;
    rows.forEach((record) => {
      const tr = document.createElement('tr');
      makeCells(record).forEach((value) => {
        const td = document.createElement('td');
        td.textContent = value;
        tr.append(td);
      });
      tbody.append(tr);
    });
  };
  const loadAcademicData = async () => {
    showMessage('academic-load-error', '');
    try {
      const [summary, marks, attendance] = await Promise.all([
        request(api + '/summary'), request(api + '/marks'), request(api + '/attendance')
      ]);
      $('stat-students').textContent = summary.totalStudents;
      $('stat-marks').textContent = summary.marksEntries;
      $('stat-average').textContent = Number(summary.averagePercentage).toFixed(2) + '%';
      $('stat-attendance').textContent = Number(summary.attendancePercentage).toFixed(2) + '%';
      renderRows('marks-tbody', 'marks-empty', marks, (m) => [
        m.studentName + ' (#' + m.studentId + ')', m.subject,
        Number(m.marksObtained) + ' / ' + Number(m.maxMarks),
        Number(m.percentage).toFixed(2) + '%', m.grade
      ]);
      renderRows('attendance-tbody', 'attendance-empty', attendance, (a) => [
        a.studentName + ' (#' + a.studentId + ')', a.attendanceDate, a.status
      ]);
    } catch (error) {
      showMessage('academic-load-error', error.message);
    }
  };

  $('marks-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    showMessage('marks-feedback', '');
    const payload = {
      studentId: Number($('marks-student').value),
      subject: $('marks-subject').value.trim(),
      maxMarks: Number($('marks-max').value),
      marksObtained: Number($('marks-obtained').value)
    };
    try {
      const saved = await request(api + '/marks', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      $('marks-form').reset();
      showMessage('marks-feedback', saved.subject + ' saved. Grade: ' + saved.grade + ' (' + Number(saved.percentage).toFixed(2) + '%).');
      await loadAcademicData();
    } catch (error) { showMessage('marks-feedback', error.message); }
  });

  $('attendance-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    showMessage('attendance-feedback', '');
    const payload = {
      studentId: Number($('attendance-student').value),
      attendanceDate: $('attendance-date').value,
      status: $('attendance-status').value
    };
    try {
      await request(api + '/attendance', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      $('attendance-form').reset();
      $('attendance-date').value = localToday();
      showMessage('attendance-feedback', 'Attendance saved successfully.');
      await loadAcademicData();
    } catch (error) { showMessage('attendance-feedback', error.message); }
  });

  $('academic-refresh').addEventListener('click', async () => {
    try { await fillStudentOptions(); } catch (error) { showMessage('academic-load-error', error.message); }
    await loadAcademicData();
  });

  const localToday = () => {
    const date = new Date();
    return [date.getFullYear(), String(date.getMonth() + 1).padStart(2, '0'), String(date.getDate()).padStart(2, '0')].join('-');
  };
  const start = async () => {
    $('attendance-date').value = localToday();
    try { await fillStudentOptions(); } catch (error) { showMessage('academic-load-error', error.message); }
    await loadAcademicData();
  };
  start();
})();

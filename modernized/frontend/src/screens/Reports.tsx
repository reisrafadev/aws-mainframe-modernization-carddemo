import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { CardDemoApi } from '../api/endpoints';
import type { ReportRequest } from '../api/types';
import { Field, Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { getToken } from '../auth/session';
import { isBlank, isNumeric, isValidDate } from '../lib/validation';
import { useXctl } from '../routes';

/** CORPT00 / CORPT00C: choose Monthly / Yearly / Custom, confirm, submit the CBTRN03C job. */
export default function Reports() {
  const [choice, setChoice] = useState({ monthly: '', yearly: '', custom: '' });
  const [d, setD] = useState({ startMonth: '', startDay: '', startYear: '', endMonth: '', endDay: '', endYear: '' });
  const [confirm, setConfirm] = useState('');
  const { msg, error, success, fromError, clear } = useScreenMessage();
  const { back } = useXctl();
  const queryClient = useQueryClient();
  const reports = useQuery({ queryKey: ['reports'], queryFn: CardDemoApi.reports, refetchInterval: 5000 });

  const submit = useMutation({
    mutationFn: (r: ReportRequest) => CardDemoApi.submitReport(r),
    onSuccess: (r) => {
      setConfirm('');
      if (r.message) success(r.message);
      queryClient.invalidateQueries({ queryKey: ['reports'] });
    },
    onError: fromError,
  });

  const customEdits = (): { field: string; message: string } | null => {
    const req: [keyof typeof d, string][] = [
      ['startMonth', 'Start Date - Month can NOT be empty...'],
      ['startDay', 'Start Date - Day can NOT be empty...'],
      ['startYear', 'Start Date - Year can NOT be empty...'],
      ['endMonth', 'End Date - Month can NOT be empty...'],
      ['endDay', 'End Date - Day can NOT be empty...'],
      ['endYear', 'End Date - Year can NOT be empty...'],
    ];
    for (const [k, m] of req) if (isBlank(d[k])) return { field: k, message: m };
    if (!isNumeric(d.startMonth) || +d.startMonth > 12) return { field: 'startMonth', message: 'Start Date - Not a valid Month...' };
    if (!isNumeric(d.startDay) || +d.startDay > 31) return { field: 'startDay', message: 'Start Date - Not a valid Day...' };
    if (!isNumeric(d.startYear)) return { field: 'startYear', message: 'Start Date - Not a valid Year...' };
    if (!isNumeric(d.endMonth) || +d.endMonth > 12) return { field: 'endMonth', message: 'End Date - Not a valid Month...' };
    if (!isNumeric(d.endDay) || +d.endDay > 31) return { field: 'endDay', message: 'End Date - Not a valid Day...' };
    if (!isNumeric(d.endYear)) return { field: 'endYear', message: 'End Date - Not a valid Year...' };
    if (!isValidDate(+d.startYear, +d.startMonth, +d.startDay)) return { field: 'startMonth', message: 'Start Date - Not a valid date...' };
    if (!isValidDate(+d.endYear, +d.endMonth, +d.endDay)) return { field: 'endMonth', message: 'End Date - Not a valid date...' };
    return null;
  };

  const enter = () => {
    const type: ReportRequest['reportType'] = !isBlank(choice.monthly) ? 'monthly' : !isBlank(choice.yearly) ? 'yearly' : !isBlank(choice.custom) ? 'custom' : '';
    if (!type) return error('Select a report type to print report...', 'monthly');
    if (type === 'custom') {
      const err = customEdits();
      if (err) return error(err.message, err.field);
    }
    const c = confirm.trim().toUpperCase();
    if (c === '') return error(`Please confirm to print the ${type[0].toUpperCase()}${type.slice(1)} report...`, 'confirm');
    if (c === 'N') { setChoice({ monthly: '', yearly: '', custom: '' }); setConfirm(''); return clear(); }
    if (c !== 'Y') return error(`"${confirm}" is not a valid value to confirm...`, 'confirm');
    submit.mutate({ reportType: type, ...(type === 'custom' ? d : {}), confirm: c });
  };

  const open = async (id: number) => {
    const res = await fetch(`/api/reports/${id}`, { headers: { Authorization: `Bearer ${getToken()}` } });
    const blob = await res.blob();
    window.open(URL.createObjectURL(blob), '_blank');
  };

  const e = (k: string) => msg.field === k;
  const setDate = (k: keyof typeof d) => (v: string) => setD((p) => ({ ...p, [k]: v }));
  return (
    <Screen tranId="CR00" program="CORPT00C" title="Transaction Reports" keys="ENTER=Continue  F3=Back"
      message={msg.text} messageType={msg.type} onEnter={enter} onKey={{ F3: () => back() }}>
      <Field label="" name="monthly" value={choice.monthly} onChange={(v) => setChoice({ ...choice, monthly: v })} length={1} hint="Monthly (Current Month)" error={e('monthly')} />
      <Field label="" name="yearly" value={choice.yearly} onChange={(v) => setChoice({ ...choice, yearly: v })} length={1} hint="Yearly (Current Year)" />
      <Field label="" name="custom" value={choice.custom} onChange={(v) => setChoice({ ...choice, custom: v })} length={1} hint="Custom (Date Range)" />
      <span className="inline" style={{ marginLeft: 32 }}>
        <Field label="Start Date :" name="startMonth" value={d.startMonth} onChange={setDate('startMonth')} length={2} error={e('startMonth')} />
        <Field label="/" name="startDay" value={d.startDay} onChange={setDate('startDay')} length={2} error={e('startDay')} />
        <Field label="/" name="startYear" value={d.startYear} onChange={setDate('startYear')} length={4} hint="(MM/DD/YYYY)" error={e('startYear')} />
      </span>
      <span className="inline" style={{ marginLeft: 32 }}>
        <Field label="  End Date :" name="endMonth" value={d.endMonth} onChange={setDate('endMonth')} length={2} error={e('endMonth')} />
        <Field label="/" name="endDay" value={d.endDay} onChange={setDate('endDay')} length={2} error={e('endDay')} />
        <Field label="/" name="endYear" value={d.endYear} onChange={setDate('endYear')} length={4} hint="(MM/DD/YYYY)" error={e('endYear')} />
      </span>
      <Field label="The Report will be submitted for printing. Please confirm: " name="confirm" value={confirm} onChange={setConfirm} length={1} hint="(Y/N)" upper error={e('confirm')} />
      <div className="section">Generated reports (batch output)</div>
      <table className="list">
        <thead><tr><th>Id</th><th>Report</th><th>Requested by</th><th>Created</th></tr></thead>
        <tbody>
          {reports.data?.slice(0, 8).map((r) => (
            <tr key={r.reportId}>
              <td>{r.reportId}</td>
              <td><a href="#" onClick={(ev) => { ev.preventDefault(); open(r.reportId); }}>{r.reportName}</a></td>
              <td>{r.requestedBy ?? 'SCHEDULER'}</td>
              <td>{r.createdAt?.replace('T', ' ').slice(0, 19)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </Screen>
  );
}

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { CardDemoApi } from '../api/endpoints';
import { Screen } from '../components/Screen';
import { useScreenMessage } from '../components/useScreenMessage';
import { useXctl } from '../routes';

/** Admin console for the Spring Batch jobs that replace the CB* programs and their JCL. */
export default function BatchJobs() {
  const { msg, success, fromError } = useScreenMessage();
  const { back } = useXctl();
  const queryClient = useQueryClient();
  const jobs = useQuery({ queryKey: ['batch-jobs'], queryFn: CardDemoApi.batchJobs });
  const executions = useQuery({ queryKey: ['batch-executions'], queryFn: CardDemoApi.executions, refetchInterval: 3000 });
  const run = useMutation({
    mutationFn: (name: string) => CardDemoApi.runJob(name, {}),
    onSuccess: (r) => {
      success(`Job ${r.jobName} submitted (execution ${r.executionId})`);
      queryClient.invalidateQueries({ queryKey: ['batch-executions'] });
    },
    onError: fromError,
  });
  return (
    <Screen tranId="CBAT" program="CB*" title="Batch Jobs" keys="F3=Back" message={msg.text} messageType={msg.type} onKey={{ F3: () => back('/CA00') }}>
      <table className="list">
        <thead><tr><th>Job</th><th>Legacy program(s)</th><th>Description</th><th /></tr></thead>
        <tbody>
          {jobs.data?.map((j) => (
            <tr key={j.name}>
              <td>{j.name}</td><td>{j.legacyPrograms}</td><td>{j.description}</td>
              <td><button type="button" onClick={() => run.mutate(j.name)}>Submit</button></td>
            </tr>
          ))}
        </tbody>
      </table>
      <div className="section">Recent executions</div>
      <table className="list">
        <thead><tr><th>Id</th><th>Job</th><th>Status</th><th>Exit code</th><th>Started</th></tr></thead>
        <tbody>
          {executions.data?.slice(0, 10).map((e) => (
            <tr key={e.executionId}>
              <td>{e.executionId}</td><td>{e.jobName}</td><td>{e.status}</td><td>{e.exitCode}</td>
              <td>{e.startTime?.replace('T', ' ').slice(0, 19)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </Screen>
  );
}

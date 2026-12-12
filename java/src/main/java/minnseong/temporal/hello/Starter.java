package minnseong.temporal.hello;

import io.temporal.api.enums.v1.WorkflowIdReusePolicy;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowFailedException;
import io.temporal.client.WorkflowOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import java.util.concurrent.TimeUnit;

public class Starter {

    public static void main(String[] args) throws InterruptedException {
        WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
        WorkflowClient client = WorkflowClient.newInstance(service);

        // Case 1: 일시적 실패 → retry → 성공
        System.out.println("=== Case 1: Transient failure → auto-retry → success ===");
        String result1 = run(client, "retry-demo", "Temporal",
                WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE);
        System.out.println("Result: " + result1);

        Thread.sleep(1000);

        // Case 2: 잘못된 입력 → FAILED (UI에 빨간색으로 표시됨)
        System.out.println("\n=== Case 2: Validation failure → FAILED in UI ===");
        try {
            run(client, "recovery-demo", "",
                    WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE_FAILED_ONLY);
        } catch (WorkflowFailedException e) {
            System.out.println("Workflow FAILED (check UI): " + e.getCause().getMessage());
        }

        Thread.sleep(1000);

        // Case 3: 동일 workflow ID로 올바른 입력 재실행 → 복구
        System.out.println("\n=== Case 3: Recover same workflow ID with valid input ===");
        String result3 = run(client, "recovery-demo", "Temporal",
                WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE_FAILED_ONLY);
        System.out.println("Recovered: " + result3);

        service.shutdown();
        service.awaitTermination(10, TimeUnit.SECONDS);
    }

    private static String run(WorkflowClient client, String workflowId, String name,
                               WorkflowIdReusePolicy reusePolicy) {
        SayHelloWorkflow workflow = client.newWorkflowStub(
                SayHelloWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue("my-task-queue")
                        .setWorkflowId(workflowId)
                        .setWorkflowIdReusePolicy(reusePolicy)
                        .build()
        );
        return workflow.sayHello(name);
    }
}

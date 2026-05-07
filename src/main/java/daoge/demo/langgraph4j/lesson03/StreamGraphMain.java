package daoge.demo.langgraph4j.lesson03;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphDefinition;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

import java.util.ArrayList;
import java.util.Map;

import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

public class StreamGraphMain {

    public static void main(String[] args) throws Exception {
        CompiledGraph<StreamState> graph = buildGraph();

        for (NodeOutput<StreamState> output : graph.stream(Map.of(
                "question", "请用 stream 展示 LangGraph4j 的执行过程"
        ))) {
            StreamState state = output.state();

            System.out.println("----- node: " + output.node() + " -----");
            System.out.println("questionType = " + state.questionType());
            System.out.println("steps = " + state.steps());
            System.out.println("answer = " + state.answer());
        }
    }

    private static CompiledGraph<StreamState> buildGraph() throws Exception {
        Map<String, Channel<?>> channels = Map.of(
                "steps", Channels.appenderWithDuplicate(ArrayList::new)
        );

        StateGraph<StreamState> graph = new StateGraph<>(channels, StreamState::new);

        graph.addNode("receive_question", node_async(state -> Map.of(
                "steps", "receive_question: 收到问题"
        )));

        graph.addNode("classify_question", node_async(state -> {
            String questionType = state.question().length() > 20 ? "long" : "short";
            return Map.of(
                    "questionType", questionType,
                    "steps", "classify_question: 判断问题类型"
            );
        }));

        graph.addNode("short_answer", node_async(state -> Map.of(
                "answer", "短问题回答。",
                "steps", "short_answer: 生成短回答"
        )));

        graph.addNode("long_answer", node_async(state -> Map.of(
                "answer", "长问题回答：stream 会在每个节点完成后产出一次 NodeOutput，因此可以观察图的执行轨迹。",
                "steps", "long_answer: 生成长回答"
        )));

        graph.addEdge(GraphDefinition.START, "receive_question");
        graph.addEdge("receive_question", "classify_question");

        graph.addConditionalEdges(
                "classify_question",
                edge_async(state -> state.questionType()),
                Map.of(
                        "short", "short_answer",
                        "long", "long_answer"
                )
        );

        graph.addEdge("short_answer", GraphDefinition.END);
        graph.addEdge("long_answer", GraphDefinition.END);

        return graph.compile();
    }
}

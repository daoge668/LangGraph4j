package daoge.demo.langgraph4j.lesson02;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphDefinition;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

import java.util.ArrayList;
import java.util.Map;

import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

public class ReducerChannelGraphMain {

    public static void main(String[] args) throws Exception {
        CompiledGraph<ReducerChannelState> graph = buildGraph();

        ReducerChannelState result = graph.invoke(Map.of(
                "question", "请解释 LangGraph4j 的 Reducer 和 Channel"
        )).orElseThrow();

        System.out.println("questionType = " + result.questionType());
        System.out.println("answer = " + result.answer());
        System.out.println("latestStep = " + result.latestStep());
        System.out.println("score = " + result.score());
        System.out.println("steps = " + result.steps());
    }

    private static CompiledGraph<ReducerChannelState> buildGraph() throws Exception {
        Map<String, Channel<?>> channels = Map.of(
                "steps", Channels.appenderWithDuplicate(ArrayList::new),
                "score", Channels.<Integer>base(Integer::sum, () -> 0)
        );

        StateGraph<ReducerChannelState> graph = new StateGraph<>(channels, ReducerChannelState::new);

        graph.addNode("receive_question", node_async(state -> Map.of(
                "steps", "receive_question: 收到用户问题",
                "latestStep", "receive_question",
                "score", 1
        )));

        graph.addNode("classify_question", node_async(state -> {
            String questionType = state.question().length() > 20 ? "long" : "short";
            return Map.of(
                    "questionType", questionType,
                    "steps", "classify_question: 判断问题长短",
                    "latestStep", "classify_question",
                    "score", 2
            );
        }));

        graph.addNode("short_answer", node_async(state -> Map.of(
                "answer", "短问题：Channel 管理字段合并，Reducer 定义合并规则。",
                "steps", "short_answer: 生成短回答",
                "latestStep", "short_answer",
                "score", 3
        )));

        graph.addNode("long_answer", node_async(state -> Map.of(
                "answer", "长问题：Channel 负责某个状态字段如何更新；Reducer 是 Channel 里真正执行 oldValue + newValue 合并逻辑的函数。",
                "steps", "long_answer: 生成长回答",
                "latestStep", "long_answer",
                "score", 5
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

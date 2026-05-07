package daoge.demo.langgraph4j.graph;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphDefinition;
import org.bsc.langgraph4j.StateGraph;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Component
public class LearningGraphRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        CompiledGraph<LearningState> graph = buildGraph();

        LearningState result = graph.invoke(Map.of(
                "question", "LangGraph4j 的图、节点、边分别是什么？"
        )).orElseThrow();

        System.out.println("===== LangGraph4j learning graph result =====");
        System.out.println("questionType = " + result.questionType());
        System.out.println("answer = " + result.answer());
    }

    private CompiledGraph<LearningState> buildGraph() throws Exception {
        StateGraph<LearningState> graph = new StateGraph<>(LearningState::new);

        graph.addNode("classify_question", node_async(state -> {
            String type = state.question().length() > 15 ? "long" : "short";
            return Map.of("questionType", type);
        }));

        graph.addNode("short_answer", node_async(state -> Map.of(
                "answer", "这是一个短问题，直接给出简短回答。"
        )));

        graph.addNode("long_answer", node_async(state -> Map.of(
                "answer", "这是一个较长的问题，先识别意图，再按步骤解释：State 保存数据，Node 处理数据，Edge 决定流程。"
        )));

        graph.addEdge(GraphDefinition.START, "classify_question");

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

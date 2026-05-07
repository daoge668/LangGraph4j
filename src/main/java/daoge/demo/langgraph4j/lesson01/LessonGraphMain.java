package daoge.demo.langgraph4j.lesson01;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphDefinition;
import org.bsc.langgraph4j.StateGraph;

import java.util.Map;

import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

public class LessonGraphMain {

    public static void main(String[] args) throws Exception {
        CompiledGraph<LessonState> graph = buildGraph();

        LessonState result = graph.invoke(Map.of(
                "question", "LangGraph4j 的图、节点、边分别是什么？"
        )).orElseThrow();

        System.out.println("question = " + result.question());
        System.out.println("questionType = " + result.questionType());
        System.out.println("answer = " + result.answer());
    }

    private static CompiledGraph<LessonState> buildGraph() throws Exception {
        StateGraph<LessonState> graph = new StateGraph<>(LessonState::new);

        graph.addNode("classify_question", node_async(state -> {
            String questionType = state.question().length() > 15 ? "long" : "short";
            return Map.of("questionType", questionType);
        }));

        graph.addNode("short_answer", node_async(state -> Map.of(
                "answer", "这是一个短问题，直接回答。"
        )));

        graph.addNode("long_answer", node_async(state -> Map.of(
                "answer", "这是一个长问题。State 保存数据，Node 处理数据，Edge 决定流程。"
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

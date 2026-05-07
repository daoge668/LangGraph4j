package daoge.demo.langgraph4j.lesson03;

import org.bsc.langgraph4j.state.AgentState;

import java.util.List;
import java.util.Map;

public class StreamState extends AgentState {

    public StreamState(Map<String, Object> initData) {
        super(initData);
    }

    public String question() {
        return this.<String>value("question").orElse("");
    }

    public String questionType() {
        return this.<String>value("questionType").orElse("");
    }

    public String answer() {
        return this.<String>value("answer").orElse("");
    }

    public List<String> steps() {
        return this.<List<String>>value("steps").orElse(List.of());
    }
}

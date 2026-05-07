package daoge.demo.langgraph4j.graph;

import org.bsc.langgraph4j.state.AgentState;

import java.util.Map;

public class LearningState extends AgentState {

    public LearningState(Map<String, Object> initData) {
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
}

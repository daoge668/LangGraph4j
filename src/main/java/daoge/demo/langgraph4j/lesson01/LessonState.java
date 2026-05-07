package daoge.demo.langgraph4j.lesson01;

import org.bsc.langgraph4j.state.AgentState;

import java.util.Map;

public class LessonState extends AgentState {

    public LessonState(Map<String, Object> initData) {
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

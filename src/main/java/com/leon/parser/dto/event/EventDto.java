package com.leon.parser.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;

public class EventDto {
    private long id;
    private String name;
    @JsonProperty("kickoff")
    private long kickOff;
    private boolean open;

    public long getId() {
        return id;
    }

    public void setId(long id){
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getKickOff(){
        return kickOff;
    }

    public void setKickOff(long kickOff) {
        this.kickOff = kickOff;
    }

    public boolean isOpen(){
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    @Override
    public String toString() {
        return name;
    }
}

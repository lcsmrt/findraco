package com.lcs.daruma.mcp.tool;

import java.util.List;

/** A group of tools of one kind; every implementation is a bean and the server serves all of them. */
public interface DarumaToolSet {

    List<DarumaTool> tools();
}

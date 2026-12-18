package org.diylc.common;

import org.diylc.appframework.simplemq.MessageDispatcher;
import org.diylc.plugins.chatbot.service.ChatbotService;
import org.diylc.plugins.cloud.service.CloudService;
import org.diylc.plugins.compare.service.CompareService;
import org.diylc.presenter.ComponentAreaIndex;
import org.diylc.presenter.ContinuityModel;

public interface IServiceManager {

  CloudService getCloudService();

  ChatbotService getChatbotService();

  CompareService getCompareService();

  MessageDispatcher<EventType> getMessageDispatcher();

  ComponentAreaIndex getComponentAreaIndex();

  ContinuityModel getContinuityModel();
}

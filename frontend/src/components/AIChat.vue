<script setup lang="ts">
import { ref, nextTick, computed } from 'vue';
import { marked } from 'marked';
import hljs from 'highlight.js';
import 'highlight.js/styles/github.css';

marked.setOptions({
  highlight: function(code, lang) {
    const language = hljs.getLanguage(lang) ? lang : 'plaintext';
    return hljs.highlight(code, { language }).value;
  },
  breaks: true,
  gfm: true
});

interface Message {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  timestamp: Date;
}

interface Conversation {
  id: string;
  title: string;
  messages: Message[];
}

const API_BASE = 'http://192.168.16.110:8888';
const BOT_ID = '7608603876765204480';
const USER_ID = 'admin';
const TOKEN = 'pat_ed1908945f1f566e9d33bd17b005a51779d49d934ccef95e92274b097f4d5bbb';

const conversations = ref<Conversation[]>([]);
const currentConversationId = ref<string | null>(null);
const inputMessage = ref('');
const isLoading = ref(false);
const messagesContainer = ref<HTMLDivElement>();
const copiedId = ref<string | null>(null);

const renderMarkdown = (content: string) => {
  if (!content) return '';
  return marked(content);
};

const copyContent = async (content: string, msgId: string) => {
  try {
    await navigator.clipboard.writeText(content);
    copiedId.value = msgId;
    setTimeout(() => {
      copiedId.value = null;
    }, 2000);
  } catch (err) {
    console.error('Failed to copy:', err);
  }
};

const createConversation = async (initialMessage?: string) => {
  try {
    const response = await fetch(`${API_BASE}/v1/conversation/create`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${TOKEN}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        bot_id: BOT_ID,
        user_id: USER_ID
      })
    });

    if (!response.ok) {
      throw new Error('Failed to create conversation');
    }

    const data = await response.json();
    const conversationId = data.data?.id;

    if (!conversationId) {
      throw new Error('No conversation ID returned');
    }

    let title = '新对话';
    if (initialMessage && typeof initialMessage === 'string' && initialMessage.trim()) {
      const msg = initialMessage.trim();
      title = msg.slice(0, 20) + (msg.length > 20 ? '...' : '');
    }

    const newConversation: Conversation = {
      id: conversationId,
      title: title,
      messages: []
    };

    conversations.value.unshift(newConversation);
    currentConversationId.value = conversationId;
    inputMessage.value = '';

    return conversationId;
  } catch (error) {
    console.error('Error creating conversation:', error);
    throw error;
  }
};

const removeDuplicateContent = (text: string): string => {
  if (!text || typeof text !== 'string' || text.length < 20) return text;
  
  const sentences = text.split(/(?<=[。！？.!?])\s*/);
  const seen = new Set<string>();
  const result: string[] = [];
  
  for (const sentence of sentences) {
    const trimmed = sentence.trim();
    if (trimmed) {
      const key = trimmed.slice(0, 50);
      if (!seen.has(key)) {
        seen.add(key);
        result.push(sentence);
      }
    }
  }
  
  return result.join('');
};

const cleanContent = (content: string): string => {
  if (!content || typeof content !== 'string') {
    return '';
  }
  let cleaned = content;
  const patterns = [
    /{"msg_type":"generate_answer_finish"[^}]*}/g,
    /,"from_unit":"[^"]*"}/g,
    /"from_unit":"[^"]*"}/g,
    /,"from_unit":""}/g,
    /"from_unit":""}/g,
    /,"msg_type":"[^"]*"[^}]*}/g,
    /"msg_type":"[^"]*"[^}]*}/g,
    /,"data":"[^}]*}/g,
    /"data":"[^}]*}/g,
    /,"finish_reason":\d+[^}]*}/g,
    /"finish_reason":\d+[^}]*}/g,
    /,"fin_data":"[^}]*}/g,
    /"fin_data":"[^}]*}/g
  ];
  
  for (const pattern of patterns) {
    cleaned = cleaned.replace(pattern, '');
  }
  
  while (cleaned.endsWith('}') || cleaned.endsWith('"') || cleaned.endsWith(',')) {
    if (cleaned.endsWith('}')) {
      cleaned = cleaned.slice(0, -1);
    } else if (cleaned.endsWith('"')) {
      cleaned = cleaned.slice(0, -1);
    } else if (cleaned.endsWith(',')) {
      cleaned = cleaned.slice(0, -1);
    }
  }
  
  cleaned = cleaned.trim();
  
  return cleaned;
};

const parseStreamData = (line: string) => {
  if (line.startsWith('data:')) {
    const jsonStr = line.slice(5).trim();
    if (jsonStr === '[DONE]') return null;
    try {
      const data = JSON.parse(jsonStr);
      if (data.msg_type === 'generate_answer_finish') {
        return null;
      }
      return data;
    } catch {
      return null;
    }
  }
  return null;
};

const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) return;

  if (!currentConversationId.value) {
    try {
      await createConversation(inputMessage.value);
    } catch {
      return;
    }
  }

  const conversation = conversations.value.find(c => c.id === currentConversationId.value);
  if (!conversation) return;

  if (conversation.title === '新对话' && inputMessage.value && typeof inputMessage.value === 'string') {
    const msg = inputMessage.value.trim();
    if (msg) {
      conversation.title = msg.slice(0, 20) + (msg.length > 20 ? '...' : '');
    }
  }

  const userInput = inputMessage.value;
  
  const messages = conversation.messages.filter(msg => msg.content && msg.content.trim());
  
  const additionalMessages = messages.map(msg => ({
    content: msg.content,
    content_type: 'text',
    role: msg.role,
    type: msg.role === 'user' ? 'question' : 'answer'
  }));

  additionalMessages.push({
    content: userInput,
    content_type: 'text',
    role: 'user',
    type: 'question'
  });
  
  const userMessage: Message = {
    id: Date.now().toString(),
    role: 'user',
    content: userInput,
    timestamp: new Date()
  };

  conversation.messages.push(userMessage);

  const assistantMessage: Message = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: new Date()
  };

  conversation.messages.push(assistantMessage);

  inputMessage.value = '';
  isLoading.value = true;

  await nextTick();
  scrollToBottom();

  try {
    const response = await fetch(`${API_BASE}/v3/chat`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${TOKEN}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        bot_id: BOT_ID,
        user_id: USER_ID,
        conversation_id: currentConversationId.value,
        stream: true,
        additional_messages: additionalMessages,
        parameters: {}
      })
    });

    if (!response.ok) {
      throw new Error('Chat request failed');
    }

    const reader = response.body?.getReader();
    const decoder = new TextDecoder();

    if (reader) {
      let buffer = '';
      const processedContent = new Set<string>();
      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        buffer += decoder.decode(value, { stream: true });
        const lines = buffer.split('\n');
        buffer = lines.pop() || '';

        for (const line of lines) {
          const data = parseStreamData(line);
          if (data && data.content) {
            const cleaned = cleanContent(data.content);
            if (cleaned) {
              const contentHash = cleaned;
              if (!processedContent.has(contentHash)) {
                processedContent.add(contentHash);
                if (!assistantMessage.content.includes(cleaned)) {
                  assistantMessage.content += cleaned;
                }
                await nextTick();
                scrollToBottom();
              }
            }
          }
        }
      }
    }
  } catch (error) {
    console.error('Error sending message:', error);
    assistantMessage.content = '抱歉，发生了错误，请重试。';
  } finally {
    isLoading.value = false;
    assistantMessage.content = cleanContent(assistantMessage.content);
    assistantMessage.content = removeDuplicateContent(assistantMessage.content);
  }
};

const selectConversation = (conversationId: string) => {
  currentConversationId.value = conversationId;
  nextTick(() => scrollToBottom());
};

const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
  }
};

const formatTime = (date: Date) => {
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
};

const handleKeyDown = (e: KeyboardEvent) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault();
    sendMessage();
  }
};

const currentMessages = computed(() => {
  if (!currentConversationId.value) return [];
  const conv = conversations.value.find(c => c.id === currentConversationId.value);
  return conv?.messages || [];
});
</script>

<template>
  <div class="chat-container">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h2 class="sidebar-title">AI 助手</h2>
        <button @click="createConversation" class="new-chat-btn" :disabled="isLoading">
          + 新对话
        </button>
      </div>
      <div class="conversation-list">
        <div
          v-for="conv in conversations"
          :key="conv.id"
          class="conversation-item"
          :class="{ active: conv.id === currentConversationId }"
          @click="selectConversation(conv.id)"
        >
          <span class="conv-icon">💬</span>
          <span class="conv-title">{{ conv.title }}</span>
        </div>
        <div v-if="conversations.length === 0" class="empty-conversations">
          暂无对话，点击"新对话"开始
        </div>
      </div>
    </aside>

    <main class="chat-main">
      <header class="chat-header">
        <div class="header-content">
          <div class="bot-avatar">🤖</div>
          <div class="header-info">
            <h3 class="bot-name">智能助手</h3>
            <span class="bot-status" :class="{ online: true }">在线</span>
          </div>
        </div>
      </header>

      <div ref="messagesContainer" class="messages-container">
        <div v-if="!currentConversationId" class="welcome-message">
          <div class="welcome-icon">👋</div>
          <h2>你好！</h2>
          <p>我是你的 AI 助手，有什么可以帮你的吗？</p>
          <div class="suggestions">
            <button @click="inputMessage = '你好，请介绍一下自己'; sendMessage()" class="suggestion-btn">
              介绍一下自己
            </button>
            <button @click="inputMessage = '帮我写一个Python脚本'; sendMessage()" class="suggestion-btn">
              帮我写代码
            </button>
            <button @click="inputMessage = '今天天气怎么样'; sendMessage()" class="suggestion-btn">
              今天天气怎么样
            </button>
          </div>
        </div>

        <div v-else class="messages-list">
          <div
            v-for="msg in currentMessages"
            :key="msg.id"
            class="message"
            :class="msg.role"
          >
            <div class="message-avatar">
              {{ msg.role === 'user' ? '👤' : '🤖' }}
            </div>
            <div class="message-content">
              <div class="message-bubble" :class="{ 'markdown-content': msg.role === 'assistant' }">
                <span v-if="msg.role === 'user'" class="user-text">{{ msg.content }}</span>
                <div v-else class="markdown-body" v-html="renderMarkdown(msg.content)"></div>
              </div>
              <div class="message-actions">
                <span class="message-time">{{ formatTime(msg.timestamp) }}</span>
                <button 
                  @click="copyContent(msg.content, msg.id)" 
                  class="copy-btn"
                  :title="copiedId === msg.id ? '已复制!' : '复制'"
                >
                  {{ copiedId === msg.id ? '✓' : '📋' }}
                </button>
              </div>
            </div>
          </div>
          <div v-if="isLoading" class="message assistant">
            <div class="message-avatar">🤖</div>
            <div class="message-content">
              <div class="message-bubble typing">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <footer class="chat-input-container">
        <div class="input-wrapper">
          <textarea
            v-model="inputMessage"
            :placeholder="isLoading ? '正在思考中...' : '输入消息...'"
            :disabled="isLoading"
            @keydown="handleKeyDown"
            rows="1"
            class="chat-input"
          />
          <button @click="sendMessage" :disabled="!inputMessage.trim() || isLoading" class="send-btn">
            {{ isLoading ? '⏳' : '➤' }}
          </button>
        </div>
      </footer>
    </main>
  </div>
</template>

<style scoped>
.chat-container {
  display: flex;
  height: calc(100vh - 80px);
  background: #f5f5f5;
}

.sidebar {
  width: 280px;
  background: #1a1a2e;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #2d2d44;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #2d2d44;
}

.sidebar-title {
  color: white;
  font-size: 1.5rem;
  margin: 0 0 15px 0;
}

.new-chat-btn {
  width: 100%;
  padding: 12px;
  background: #00d4ff;
  color: #1a1a2e;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s;
}

.new-chat-btn:hover:not(:disabled) {
  background: #00b8e0;
}

.new-chat-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  color: #b0b0c3;
  transition: all 0.2s;
  margin-bottom: 5px;
}

.conversation-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.conversation-item.active {
  background: rgba(0, 212, 255, 0.2);
  color: white;
}

.conv-icon {
  font-size: 1.2rem;
}

.conv-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-conversations {
  text-align: center;
  color: #666;
  padding: 40px 20px;
  font-size: 0.95rem;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
}

.chat-header {
  padding: 15px 25px;
  border-bottom: 1px solid #e5e5e5;
  background: white;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.bot-avatar {
  font-size: 2.5rem;
}

.header-info h3 {
  margin: 0;
  color: #333;
  font-size: 1.2rem;
}

.bot-status {
  font-size: 0.85rem;
  color: #888;
}

.bot-status.online {
  color: #4caf50;
}

.bot-status.online::before {
  content: '● ';
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.welcome-message {
  text-align: center;
  padding: 60px 20px;
}

.welcome-icon {
  font-size: 4rem;
  margin-bottom: 20px;
}

.welcome-message h2 {
  color: #333;
  margin: 0 0 10px 0;
  font-size: 1.8rem;
}

.welcome-message p {
  color: #666;
  margin: 0 0 30px 0;
  font-size: 1.1rem;
}

.suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.suggestion-btn {
  padding: 10px 20px;
  background: #f0f0f0;
  border: 1px solid #ddd;
  border-radius: 20px;
  cursor: pointer;
  font-size: 0.95rem;
  color: #333;
  transition: all 0.2s;
}

.suggestion-btn:hover {
  background: #e0e0e0;
  border-color: #bbb;
}

.messages-list {
  max-width: 900px;
  margin: 0 auto;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  font-size: 1.8rem;
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f0f0f0;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 5px;
  max-width: 70%;
}

.message.user .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 18px;
  background: #f0f0f0;
  color: #333;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.message.user .message-bubble {
  background: #00d4ff;
  color: white;
}

.user-text {
  white-space: pre-wrap;
}

.message-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.message-time {
  font-size: 0.75rem;
  color: #999;
  padding: 0 5px;
}

.copy-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  font-size: 1rem;
  padding: 2px 6px;
  border-radius: 4px;
  transition: all 0.2s;
  opacity: 0.6;
}

.copy-btn:hover {
  background: rgba(0, 0, 0, 0.1);
  opacity: 1;
}

.message.user .copy-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.typing {
  display: flex;
  gap: 4px;
  padding: 16px;
}

.typing span {
  width: 8px;
  height: 8px;
  background: #999;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.chat-input-container {
  padding: 15px 25px;
  border-top: 1px solid #e5e5e5;
  background: white;
}

.input-wrapper {
  display: flex;
  gap: 10px;
  max-width: 900px;
  margin: 0 auto;
}

.chat-input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #ddd;
  border-radius: 24px;
  font-size: 1rem;
  resize: none;
  max-height: 120px;
  font-family: inherit;
  line-height: 1.5;
}

.chat-input:focus {
  outline: none;
  border-color: #00d4ff;
}

.chat-input:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

.send-btn {
  width: 48px;
  height: 48px;
  border: none;
  border-radius: 50%;
  background: #00d4ff;
  color: white;
  cursor: pointer;
  font-size: 1.2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  background: #00b8e0;
}

.send-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style>

<style>
.markdown-body {
  color: #333;
  line-height: 1.7;
  word-wrap: break-word;
}

.markdown-body * {
  box-sizing: border-box;
}

.markdown-body h1,
.markdown-body h2,
.markdown-body h3,
.markdown-body h4,
.markdown-body h5,
.markdown-body h6 {
  margin-top: 1.5em;
  margin-bottom: 0.5em;
  font-weight: 600;
  line-height: 1.3;
}

.markdown-body h1 {
  font-size: 1.5em;
  border-bottom: 1px solid #e5e5e5;
  padding-bottom: 0.3em;
}

.markdown-body h2 {
  font-size: 1.3em;
  border-bottom: 1px solid #eee;
  padding-bottom: 0.3em;
}

.markdown-body h3 {
  font-size: 1.15em;
}

.markdown-body h4 {
  font-size: 1em;
}

.markdown-body p {
  margin-top: 0;
  margin-bottom: 1em;
}

.markdown-body ul,
.markdown-body ol {
  margin-top: 0;
  margin-bottom: 1em;
  padding-left: 2em;
}

.markdown-body li {
  margin-bottom: 0.25em;
}

.markdown-body code {
  background: rgba(0, 0, 0, 0.05);
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-size: 0.9em;
  font-family: 'Fira Code', 'Consolas', 'Monaco', monospace;
}

.markdown-body pre {
  margin-top: 0;
  margin-bottom: 1em;
  padding: 1em;
  border-radius: 6px;
  background: #f6f8fa;
  overflow-x: auto;
}

.markdown-body pre code {
  background: transparent;
  padding: 0;
  font-size: 0.9em;
}

.markdown-body blockquote {
  margin: 0;
  padding: 0 1em;
  color: #666;
  border-left: 0.25em solid #ddd;
  margin-bottom: 1em;
}

.markdown-body table {
  border-spacing: 0;
  border-collapse: collapse;
  margin-bottom: 1em;
  width: 100%;
}

.markdown-body th,
.markdown-body td {
  padding: 0.5em 1em;
  border: 1px solid #ddd;
}

.markdown-body th {
  background: #f6f8fa;
  font-weight: 600;
}

.markdown-body a {
  color: #0366d6;
  text-decoration: none;
}

.markdown-body a:hover {
  text-decoration: underline;
}

.markdown-body img {
  max-width: 100%;
  height: auto;
}

.markdown-body hr {
  height: 0.25em;
  padding: 0;
  margin: 1.5em 0;
  background-color: #e5e5e5;
  border: 0;
}

.markdown-body strong {
  font-weight: 600;
}

.markdown-body em {
  font-style: italic;
}

.markdown-body del {
  text-decoration: line-through;
}
</style>

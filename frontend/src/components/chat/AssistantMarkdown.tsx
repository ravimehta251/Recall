import Markdown from 'react-markdown'
import rehypeRaw from 'rehype-raw'
import rehypeSanitize, { defaultSchema } from 'rehype-sanitize'
import remarkGfm from 'remark-gfm'

const safeSchema = {
  ...defaultSchema,
  tagNames: defaultSchema.tagNames?.filter((tag) => tag !== 'img' && tag !== 'input'),
}

export function AssistantMarkdown({ content }: { content: string }) {
  return (
    <div className="assistant-markdown">
      <Markdown
        remarkPlugins={[remarkGfm]}
        rehypePlugins={[[rehypeRaw, { tagfilter: true }], [rehypeSanitize, safeSchema]]}
        components={{
          table: ({ children }) => <div className="assistant-table-wrap"><table>{children}</table></div>,
        }}
      >
        {content}
      </Markdown>
    </div>
  )
}

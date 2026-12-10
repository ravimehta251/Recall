import { renderToStaticMarkup } from 'react-dom/server'
import { describe, expect, it } from 'vitest'
import { AssistantMarkdown } from './AssistantMarkdown'

describe('AssistantMarkdown', () => {
  it('renders headings, emphasis, a table, and line breaks from an assistant reply', () => {
    const content = '**Recall**\n\n| Aspect | Details |\n| --- | --- |\n| Purpose | Search documents<br>Show citations |'
    const html = renderToStaticMarkup(<AssistantMarkdown content={content} />)

    expect(html).toContain('<strong>Recall</strong>')
    expect(html).toContain('<table>')
    expect(html).toContain('<th>Aspect</th>')
    expect(html).toContain('Search documents<br/>Show citations')
    expect(html).not.toContain('&lt;br&gt;')
  })

  it('removes unsafe HTML from model output', () => {
    const html = renderToStaticMarkup(
      <AssistantMarkdown content={'Safe<script>alert(1)</script><img src="https://example.com/tracker">'} />,
    )

    expect(html).not.toContain('<script')
    expect(html).not.toContain('<img')
    expect(html).toContain('&lt;script&gt;')
  })
})

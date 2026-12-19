import { beforeEach, describe, expect, it, vi } from 'vitest'

const loadReportMock = vi.fn()

vi.mock('@/stores/reportStore', () => ({
  reportStore: () => ({ loadReport: loadReportMock })
}))

vi.mock('@jplag/parser', () => ({
  ReportFileHandler: class {
    extractContent = vi.fn().mockResolvedValue({ files: new Map(), submissionFiles: [] })
  }
}))

import { canLoadFile, loadReport } from '../../../src/stores/fileLoading'

describe('Test Report File Loading', () => {
  const fetchMock = vi.fn()

  beforeEach(() => {
    vi.clearAllMocks()
    fetchMock.mockImplementation(async () => ({
      status: 200,
      blob: async () => new Blob(['report'], { type: 'application/octet-stream' })
    }))
    vi.stubGlobal('fetch', fetchMock)
    vi.stubGlobal('window', { location: { origin: 'http://localhost' } })
    vi.stubGlobal('document', { location: { search: '' } })
  })

  it('Fetches the local report file only once when checking and loading it', async () => {
    expect(await canLoadFile()).toEqual(true)
    await loadReport()

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(loadReportMock).toHaveBeenCalledTimes(1)
  })

  it('Fetches the local report file only once when loading it', async () => {
    await loadReport()

    expect(fetchMock).toHaveBeenCalledTimes(1)
    expect(loadReportMock).toHaveBeenCalledTimes(1)
  })

  it('Does not load a report when the local report file is missing', async () => {
    fetchMock.mockImplementation(async () => ({ status: 404 }))

    expect(await canLoadFile()).toEqual(false)
    await expect(loadReport()).rejects.toThrow('No report file found')
  })
})

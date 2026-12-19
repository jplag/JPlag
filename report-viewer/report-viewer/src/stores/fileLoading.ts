import { reportStore } from '@/stores/reportStore'
import { ReportFileHandler } from '@jplag/parser'

export const REPORT_FILE_NAME = 'results.jplag'

/**
 * The local report file found by the last probe. It is kept so that the request that checked for the file
 * is the only one: the next load uses this copy instead of fetching the file again.
 */
let probedLocalReportFile: Blob | null = null

export async function loadReport(): Promise<void> {
  let reportFile: Blob | null = null
  let reportName: string = REPORT_FILE_NAME
  const localReportFile = await findLocalReportFile()
  if (localReportFile) {
    reportFile = localReportFile
    probedLocalReportFile = null
  } else if (import.meta.env.MODE == 'demo' || import.meta.env.MODE == 'dev-demo') {
    reportFile = await getLocalFile('example.jplag')
    reportName = 'progpedia.jplag'
  } else if (getQueryFileUrl() !== null) {
    const queryURL = new URL(getQueryFileUrl()!)
    const response = await fetch(queryURL)
    reportFile = await response.blob()

    const urlParts = queryURL.pathname.split('/')
    const lastUrlPart = urlParts[urlParts.length - 1]
    if (lastUrlPart?.endsWith('.jplag')) {
      reportName = lastUrlPart
    }
  }
  if (!reportFile) {
    throw new Error(`No report file found. Please provide a valid report file.`)
  }

  const report = await new ReportFileHandler().extractContent(reportFile)
  reportStore().loadReport(report.files, report.submissionFiles, reportName)
}

async function getLocalFile(path: string): Promise<Blob | null> {
  const request = await fetch(`${window.location.origin}${import.meta.env.BASE_URL}${path}`)
  if (request.status == 200) {
    const blob = await request.blob()
    // Check that file is not the index.html
    if (blob.type.includes('text/html')) {
      throw new Error(`Could not find ${path} in local files.`)
    }
    return blob
  } else {
    throw new Error(`Could not find ${path} in local files.`)
  }
}

async function findLocalReportFile(): Promise<Blob | null> {
  if (probedLocalReportFile) {
    return probedLocalReportFile
  }
  try {
    probedLocalReportFile = await getLocalFile(REPORT_FILE_NAME)
    return probedLocalReportFile
    /* eslint-disable @typescript-eslint/no-unused-vars */
  } catch (e) {
    return null
  }
  /* eslint-enable @typescript-eslint/no-unused-vars */
}

function getQueryFileUrl() {
  const urlParameters = new URLSearchParams(document.location.search)
  return urlParameters.get('file')
}

/**
 * Checks whether the loadReport function is able to load a report
 */
export async function canLoadFile() {
  return (await findLocalReportFile()) !== null || getQueryFileUrl() !== null
}

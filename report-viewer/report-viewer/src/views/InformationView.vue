<template>
  <div
    class="grid grid-cols-1 grid-rows-[auto_auto_auto] gap-5 md:grid-cols-2 md:grid-rows-[auto_1fr] md:gap-y-2 md:overflow-hidden print:grid-cols-1 print:grid-rows-[auto_auto]"
  >
    <div class="md:col-span-2">
      <BackButton />
    </div>
    <ContainerComponent class="infoContainer print:border-none!">
      <h2>Run Options:</h2>

      <ScrollableComponent class="grow px-4 pt-2">
        <div class="flex flex-col gap-5">
          <div class="flex flex-col gap-2">
            <h3 class="font-bold">Submission Files:</h3>
            <TextInformation label="Submission Directories">{{
              options.submissionFileOptions.submissionDirectories.join(', ')
            }}</TextInformation>
            <TextInformation label="Old Directories">{{
              options.submissionFileOptions.oldSubmissionDirectories.join(', ')
            }}</TextInformation>
            <TextInformation label="Base Directory">{{
              options.submissionFileOptions.baseCodeSubmissionDirectory
            }}</TextInformation>
            <TextInformation label="Subdirectory Name">{{
              options.submissionFileOptions.subdirectoryName
            }}</TextInformation>
            <TextInformation label="Exclusion File Name">{{
              options.submissionFileOptions.exclusionFileName
            }}</TextInformation>
          </div>

          <div class="flex flex-col gap-2">
            <h3 class="font-bold">Parsing:</h3>
            <TextInformation label="Language">{{
              options.parsingOptions.language
            }}</TextInformation>
            <TextInformation label="Min Token Match">{{
              options.parsingOptions.minimumMatchLength
            }}</TextInformation>
            <TextInformation label="File Suffixes">{{
              options.parsingOptions.fileSuffixes.join(', ')
            }}</TextInformation>
            <TextInformation label="Similarity Metric">{{
              MetricTypes.METRIC_MAP[options.parsingOptions.similarityMetric].longName
            }}</TextInformation>
            <TextInformation label="Similarity Threshold">{{
              options.parsingOptions.similarityThreshold
            }}</TextInformation>
          </div>

          <div class="flex flex-col gap-2">
            <h3 class="font-bold">Reporting:</h3>
            <TextInformation label="Max Comparison Count">{{
              options.reportingOptions.maximumNumberOfComparisons
            }}</TextInformation>
            <TextInformation label="Result File Name">{{
              reportStore().getReportFileName()
            }}</TextInformation>
          </div>

          <div v-if="options.clusteringOptions.enabled" class="flex flex-col gap-2">
            <h3 class="font-bold">Clustering:</h3>
            <TextInformation label="Similarity Metric">{{
              MetricTypes.METRIC_MAP[options.clusteringOptions.similarityMetric].longName
            }}</TextInformation>
            <TextInformation label="Algorithm">{{
              options.clusteringOptions.algorithm
            }}</TextInformation>

            <div
              v-if="options.clusteringOptions.algorithm.toLowerCase() == 'spectral'"
              class="space-y-2"
            >
              <TextInformation label="Spectral Bandwidth">{{
                options.clusteringOptions.spectralKernelBandwidth
              }}</TextInformation>
              <TextInformation label="Spectral Gaussian Process Variance">{{
                options.clusteringOptions.spectralGaussianProcessVariance
              }}</TextInformation>
              <TextInformation label="Spectral Min Runs">{{
                options.clusteringOptions.spectralMinRuns
              }}</TextInformation>
              <TextInformation label="Spectral Max Runs">{{
                options.clusteringOptions.spectralMaxRuns
              }}</TextInformation>
              <TextInformation label="K-Means Iterations">{{
                options.clusteringOptions.spectralMaxKMeansIterationPerRun
              }}</TextInformation>
            </div>

            <TextInformation v-else label="Agglomerative Threshold">{{
              options.clusteringOptions.agglomerativeThreshold
            }}</TextInformation>

            <TextInformation label="Preprocessor">{{
              options.clusteringOptions.preprocessor
            }}</TextInformation>
            <TextInformation label="Preprocessor Threshold">{{
              options.clusteringOptions.preprocessorThreshold
            }}</TextInformation>
            <TextInformation label="Preprocessor Percentile">{{
              options.clusteringOptions.preprocessorPercentile
            }}</TextInformation>
            <TextInformation label="Inter Cluster Similarity">{{
              options.clusteringOptions.agglomerativeInterClusterSimilarity
            }}</TextInformation>
          </div>

          <div v-if="options.mergingOptions.enabled" class="flex flex-col gap-2">
            <h3 class="font-bold">Match Merging:</h3>
            <TextInformation label="Min Neighbor Length">{{
              options.mergingOptions.minimumNeighborLength
            }}</TextInformation>
            <TextInformation label="Max Gap Size"
              >{{ options.mergingOptions.maximumGapSize }} }}</TextInformation
            >
            <TextInformation label="Min Required Merges"
              >{{ options.mergingOptions.minimumRequiredMerges }} }}</TextInformation
            >
          </div>

          <div v-if="options.frequencyAnalysisOptions.enabled" class="flex flex-col gap-2">
            <h3 class="font-bold">Frequency Analysis:</h3>
            <TextInformation label="Frequency Analysis Strategy">{{
              options.frequencyAnalysisOptions.frequencyStrategy
            }}</TextInformation>
            <TextInformation label="Frequency Strategy Min">{{
              options.frequencyAnalysisOptions.frequencyStrategyMinValue
            }}</TextInformation>
            <TextInformation label="Weighting Function">{{
              options.frequencyAnalysisOptions.weightingFunction
            }}</TextInformation>
            <TextInformation label="Weighting Factor">{{
              options.frequencyAnalysisOptions.weightingFactor
            }}</TextInformation>
          </div>
        </div>
      </ScrollableComponent>
    </ContainerComponent>

    <ContainerComponent class="infoContainer print:border-none!">
      <h2>Run Data:</h2>

      <ScrollableComponent class="grow px-4 pt-2">
        <TextInformation label="Date of Execution" class="pb-1"
          ><span class="flex gap-1.5"
            ><span>{{ getDateString(dateOfExecution) }}</span>
            <span class="text-font/40">{{ getTimeZoneString(dateOfExecution) }}</span></span
          ></TextInformation
        >
        <TextInformation label="Tokenization Duration" class="pb-1"
          >{{ runInformation.tokenizationTime }} ms</TextInformation
        >
        <TextInformation label="Comparison Duration" class="pb-1"
          >{{ runInformation.comparisonTime }} ms</TextInformation
        >
        <TextInformation label="Total Submissions" class="pb-1">{{
          reportStore().getSubmissionCount()
        }}</TextInformation>
        <TextInformation label="Total Comparisons" class="pb-1">{{
          runInformation.totalComparisons
        }}</TextInformation>
        <TextInformation label="Shown Comparisons" class="pb-1">{{
          reportStore().includedComparisonCount()
        }}</TextInformation>
        <TextInformation label="Missing Comparisons" class="pb-1">{{
          missingComparisons
        }}</TextInformation>
        <TextInformation label="Failed Submissions" class="pb-1">
          <FailedSubmissionsDisplay
            v-if="runInformation.failedSubmissions.length > 0"
            :submissions="runInformation.failedSubmissions"
          />
          <span v-else>None</span>
        </TextInformation>
      </ScrollableComponent>
    </ContainerComponent>
  </div>
</template>

<script setup lang="ts">
import { ContainerComponent, TextInformation, ScrollableComponent } from '@jplag/ui-components/base'
import { FailedSubmissionsDisplay, MetricTypes } from '@jplag/ui-components/widget'
import { reportStore } from '@/stores/reportStore'
import { computed, onErrorCaptured } from 'vue'
import { redirectOnError } from '@/router'
import BackButton from '@/components/BackButton.vue'

const runInformation = computed(() => reportStore().getRunInformation())
const options = computed(() => reportStore().getCliOptions())

const missingComparisons = computed(
  () => runInformation.value.totalComparisons - reportStore().includedComparisonCount()
)

const dateOfExecution = computed(() => new Date(runInformation.value.dateOfExecution))

function getDateString(date: Date) {
  const months = [
    'Jan',
    'Feb',
    'Mar',
    'Apr',
    'May',
    'Jun',
    'Jul',
    'Aug',
    'Sep',
    'Oct',
    'Nov',
    'Dec'
  ]
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${months[date.getMonth()]} ${pad(date.getDate())} ${date.getFullYear()} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function getTimeZoneString(date: Date) {
  return date.toTimeString().slice(9)
}

onErrorCaptured((error) => {
  redirectOnError(error, 'Error displaying information:\n', 'OverviewView', 'Back to overview')
  return false
})
</script>

<style scoped>
@reference "@jplag/ui-components/style/style.css";

.infoContainer {
  @apply flex flex-col overflow-hidden print:min-h-fit print:overflow-visible;
}
</style>

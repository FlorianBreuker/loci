export interface MapRequestDto {
  query: string;
  from: string;
  to: string;
}

export enum TimeRangeEnum {
  Hours24 = '24 h',
  Days7 = '7 days',
  Days30 = '30 days',
}

export const buildMapRequestDto = (query: string, timeRange: TimeRangeEnum): MapRequestDto => {
  const toDate = new Date();
  const fromDate = new Date();

  switch (timeRange) {
    case TimeRangeEnum.Hours24:
      fromDate.setHours(fromDate.getHours() - 24);
      break;
    case TimeRangeEnum.Days7:
      fromDate.setDate(fromDate.getDate() - 7);
      break;
    case TimeRangeEnum.Days30:
      fromDate.setDate(fromDate.getDate() - 30);
      break;
    default:
      fromDate.setDate(fromDate.getDate() - 7);
      break;
  }

  return {
    query: query,
    from: fromDate.toISOString(),
    to: toDate.toISOString()
  };
}

import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import RiskBadge from './RiskBadge';

describe('RiskBadge', () => {
  it.each([
    ['high', '高风险'],
    ['mid', '中风险'],
    ['low', '低风险'],
    [undefined, '未知'],
  ])('renders %s as %s', (level, expected) => {
    render(<RiskBadge level={level} showIcon={false} />);
    expect(screen.getByText(expected)).toBeInTheDocument();
  });
});

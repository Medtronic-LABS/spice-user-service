-- Revert API role permission path from ['/', 'NURSE'] back to ['/'].
UPDATE API_ROLE_PERMISSION ARP
SET
    API = '/'
WHERE
    ARP."type" = 'API_PERMISSION'
  AND ARP.API = '{/,NURSE}'
  AND ARP.ROLES::TEXT NOT LIKE '%NURSE%';
